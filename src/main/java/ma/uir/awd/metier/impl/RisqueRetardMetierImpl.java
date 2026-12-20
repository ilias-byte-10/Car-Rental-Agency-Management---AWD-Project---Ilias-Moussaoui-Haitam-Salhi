package ma.uir.awd.metier.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IModeleMLDao;
import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.metier.ml.EntraineurRisque;
import ma.uir.awd.metier.ml.ExtracteurFeatures;
import ma.uir.awd.metier.ml.JeuDeDonnees;
import ma.uir.awd.metier.ml.MetriquesModele;
import ma.uir.awd.metier.ml.ModeleRisque;
import ma.uir.awd.metier.ml.PredictionRisque;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.ModeleML;
import ma.uir.awd.model.Reservation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Pipeline de la slide 20 : lire (ILocationDao.findTerminees) → features → split temporel
 * → Random Forest + 2 baselines → évaluation → fichier .ser + ligne ModeleML.
 * Le modèle est gardé en mémoire : une prédiction ne relit ni ne réentraîne rien.
 */
public class RisqueRetardMetierImpl implements IRisqueRetardMetier {

    private static final Logger LOG = LogManager.getLogger(RisqueRetardMetierImpl.class);
    static final String TACHE = "Risque de retard au pick-up";
    static final int MIN_LOCATIONS = 100;
    private static final DateTimeFormatter HORODATAGE = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final ILocationDao locationDao;
    private final IModeleMLDao modeleDao;
    private final Path dossier;
    private final int nbArbres;

    private volatile ModeleRisque modele;
    private volatile String fichierCharge;

    public RisqueRetardMetierImpl(ILocationDao locationDao, IModeleMLDao modeleDao, Path dossier, int nbArbres) {
        this.locationDao = locationDao;
        this.modeleDao = modeleDao;
        this.dossier = dossier;
        this.nbArbres = nbArbres;
    }

    @Override
    public void charger() {
        ModeleML actif = modeleDao.findActif();
        if (actif == null) {
            modele = null;
            fichierCharge = null;
            LOG.info("Aucun modèle ML actif : entraînez-en un depuis l'espace administrateur.");
            return;
        }
        ModeleRisque m = lire(actif.getCheminFichier());
        modele = m;
        fichierCharge = m == null ? null : actif.getCheminFichier();
        if (m != null) {
            LOG.info("Modèle ML chargé : {} (F1 = {})", actif.getCheminFichier(), String.format("%.3f", actif.getF1Modele()));
        }
    }

    @Override
    public boolean estPret() {
        return modele != null;
    }

    @Override
    public PredictionRisque predire(Reservation reservation) {
        return predire(reservation, LocalDate.now());
    }

    PredictionRisque predire(Reservation r, LocalDate dateDepart) {
        ModeleRisque m = modele;
        if (m == null) {
            return null;
        }
        List<Location> historique = locationDao.findTermineesByClient(r.getClient().getId());
        double[] x = ExtracteurFeatures.extraire(r, dateDepart, historique, m.getCategories());
        return new PredictionRisque(m.probabiliteRetard(x), m.getSeuil());
    }

    @Override
    public MetriquesModele entrainer() {
        List<Location> terminees = locationDao.findTerminees();
        if (terminees.size() < MIN_LOCATIONS) {
            throw new ValidationException("Pas assez de données : " + terminees.size()
                    + " locations terminées, il en faut au moins " + MIN_LOCATIONS + ".");
        }
        List<String> categories = terminees.stream()
                .map(l -> l.getReservation().getVehicule().getCategorie().getLibelle())
                .distinct().sorted().collect(Collectors.toList());

        JeuDeDonnees jd = JeuDeDonnees.construire(terminees, categories);
        EntraineurRisque.Resultat res;
        try {
            res = EntraineurRisque.entrainer(jd, categories, nbArbres);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }

        LocalDateTime maintenant = LocalDateTime.now();
        Path fichier = dossier.resolve("risque-retard-" + maintenant.format(HORODATAGE) + ".ser").toAbsolutePath();
        try {
            res.getModele().enregistrer(fichier);
        } catch (IOException e) {
            throw new MetierException("Impossible d'écrire le modèle dans " + fichier + " : " + e.getMessage(), e);
        }

        for (ModeleML ancien : modeleDao.findHistorique()) {
            if (ancien.isActif()) {
                ancien.setActif(false);
                modeleDao.update(ancien);
            }
        }
        ModeleRisque m = res.getModele();
        ModeleML trace = new ModeleML();
        trace.setTache(TACHE);
        trace.setAlgorithme("RandomForest (Smile 3.1.1, " + m.getNbArbres() + " arbres)");
        trace.setEntraineLe(maintenant);
        trace.setF1Modele(m.getF1());
        trace.setF1Baseline(Math.max(m.getF1Majoritaire(), m.getF1Regle()));
        trace.setAccuracy(m.getAccuracy());
        trace.setNbTrain(res.getNbTrain());
        trace.setNbTest(res.getNbTest());
        trace.setCheminFichier(fichier.toString());
        trace.setActif(true);
        modeleDao.save(trace);

        modele = m;
        fichierCharge = fichier.toString();
        LOG.info("Modèle ML entraîné : F1 = {} (baseline {}), seuil {}", String.format("%.3f", m.getF1()),
                String.format("%.3f", trace.getF1Baseline()), m.getSeuil());
        return new MetriquesModele(trace, m);
    }

    @Override
    public MetriquesModele dernieresMetriques() {
        ModeleML actif = modeleDao.findActif();
        if (actif == null) {
            return null;
        }
        ModeleRisque details = actif.getCheminFichier().equals(fichierCharge) ? modele : lire(actif.getCheminFichier());
        return new MetriquesModele(actif, details);
    }

    @Override
    public List<ModeleML> historique() {
        return modeleDao.findHistorique();
    }

    private static ModeleRisque lire(String chemin) {
        Path fichier = Paths.get(chemin);
        if (!Files.isReadable(fichier)) {
            LOG.warn("Fichier du modèle introuvable : {}", chemin);
            return null;
        }
        try {
            return ModeleRisque.charger(fichier);
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            LOG.warn("Fichier du modèle illisible : {} ({})", chemin, e.toString());
            return null;
        }
    }
}
