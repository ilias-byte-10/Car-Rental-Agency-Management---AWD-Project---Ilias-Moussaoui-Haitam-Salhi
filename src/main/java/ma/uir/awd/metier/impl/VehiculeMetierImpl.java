package ma.uir.awd.metier.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import ma.uir.awd.dao.DaoException;
import ma.uir.awd.dao.ICategorieDao;
import ma.uir.awd.dao.IMaintenanceDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.metier.VehiculeIndisponibleException;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

public class VehiculeMetierImpl implements IVehiculeMetier {

    private final IVehiculeDao vehiculeDao;
    private final IMaintenanceDao maintenanceDao;
    private final ICategorieDao categorieDao;

    public VehiculeMetierImpl(IVehiculeDao vehiculeDao, IMaintenanceDao maintenanceDao, ICategorieDao categorieDao) {
        this.vehiculeDao = vehiculeDao;
        this.maintenanceDao = maintenanceDao;
        this.categorieDao = categorieDao;
    }

    @Override
    public List<Vehicule> lister() {
        return vehiculeDao.findAll();
    }

    @Override
    public Vehicule trouver(Long id) {
        return vehiculeDao.findById(id);
    }

    @Override
    public Vehicule enregistrer(Vehicule d, Long categorieId) {
        String marque = Verif.obligatoire(d.getMarque(), "marque", "La marque", 40);
        String modele = Verif.obligatoire(d.getModele(), "modele", "Le modèle", 60);
        String immat = Verif.obligatoire(d.getImmatriculation(), "immatriculation", "L'immatriculation", 20)
                .toUpperCase(Locale.ROOT);
        if (d.getCarburant() == null) {
            throw new ValidationException("carburant", "Le carburant est obligatoire.");
        }
        if (d.getBoite() == null) {
            throw new ValidationException("boite", "La boîte de vitesses est obligatoire.");
        }
        if (d.getNbPlaces() < 1 || d.getNbPlaces() > 9) {
            throw new ValidationException("nbPlaces", "Le nombre de places doit être compris entre 1 et 9.");
        }
        Verif.strictementPositif(d.getTarifJournalier(), "tarifJournalier", "Le tarif journalier");
        if (d.getKilometrage() < 0) {
            throw new ValidationException("kilometrage", "Le kilométrage doit être positif ou nul.");
        }
        Categorie categorie = categorieDao.findById(categorieId);
        if (categorie == null) {
            throw new ValidationException("categorieId", "Choisissez une catégorie.");
        }
        boolean doublon = vehiculeDao.findAll().stream()
                .anyMatch(v -> v.getImmatriculation().equalsIgnoreCase(immat) && !v.getId().equals(d.getId()));
        if (doublon) {
            throw new ValidationException("immatriculation", "Un véhicule porte déjà cette immatriculation.");
        }

        Vehicule cible;
        if (d.getId() == null) {
            cible = new Vehicule();
            cible.setStatut(StatutVehicule.DISPONIBLE);
        } else {
            cible = Verif.trouve(vehiculeDao.findById(d.getId()), "Véhicule introuvable.");
            if (d.getKilometrage() < cible.getKilometrage()) {
                throw new ValidationException("kilometrage", "Le compteur ne peut pas reculer (actuel : "
                        + cible.getKilometrage() + " km).");
            }
        }
        // Le statut n'est jamais modifié ici : il suit les pick-up, retours et maintenances.
        cible.setMarque(marque);
        cible.setModele(modele);
        cible.setImmatriculation(immat);
        cible.setCarburant(d.getCarburant());
        cible.setBoite(d.getBoite());
        cible.setNbPlaces(d.getNbPlaces());
        cible.setTarifJournalier(d.getTarifJournalier().setScale(2, RoundingMode.HALF_UP));
        cible.setKilometrage(d.getKilometrage());
        cible.setPhoto(Verif.facultatif(d.getPhoto(), "photo", "La photo", 255));
        cible.setCategorie(categorie);
        return cible.getId() == null ? vehiculeDao.save(cible) : vehiculeDao.update(cible);
    }

    @Override
    public void supprimer(Long id) {
        Vehicule v = Verif.trouve(vehiculeDao.findById(id), "Véhicule introuvable.");
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new MetierException("Ce véhicule est actuellement loué.");
        }
        try {
            vehiculeDao.delete(v);
        } catch (DaoException e) {
            throw new MetierException("Ce véhicule a un historique (réservations, maintenances) : suppression impossible.", e);
        }
    }

    @Override
    public List<Vehicule> rechercher(CritereRecherche c) {
        if (c.getDateDebut() != null || c.getDateFin() != null) {
            verifierPeriode(c.getDateDebut(), c.getDateFin());
        }
        if (c.getPrixMax() != null && c.getPrixMax().signum() <= 0) {
            throw new ValidationException("prixMax", "Le prix maximum doit être positif.");
        }
        return vehiculeDao.rechercher(c);
    }

    @Override
    public List<Vehicule> disponibles(LocalDate debut, LocalDate fin) {
        verifierPeriode(debut, fin);
        return vehiculeDao.findDisponibles(debut, fin);
    }

    @Override
    public Maintenance mettreEnMaintenance(Long vehiculeId, Maintenance m) {
        Vehicule v = Verif.trouve(vehiculeDao.findById(vehiculeId), "Véhicule introuvable.");
        if (v.getStatut() == StatutVehicule.EN_MAINTENANCE) {
            throw new VehiculeIndisponibleException("Ce véhicule est déjà en maintenance.");
        }
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new VehiculeIndisponibleException("Ce véhicule est loué : enregistrez d'abord son retour.");
        }
        m.setType(Verif.obligatoire(m.getType(), "type", "Le type de maintenance", 40));
        m.setDescription(Verif.facultatif(m.getDescription(), "description", "La description", 500));
        if (m.getDateDebut() == null) {
            m.setDateDebut(LocalDate.now());
        }
        if (m.getDateDebut().isAfter(LocalDate.now())) {
            throw new ValidationException("dateDebut", "La date de début ne peut pas être dans le futur.");
        }
        m.setId(null);
        m.setDateFin(null);
        m.setCout(null);
        m.setKilometrage(v.getKilometrage());
        m.setVehicule(v);
        maintenanceDao.save(m);
        v.setStatut(StatutVehicule.EN_MAINTENANCE);
        vehiculeDao.update(v);
        return m;
    }

    @Override
    public Maintenance terminerMaintenance(Long vehiculeId, LocalDate dateFin, BigDecimal cout) {
        Vehicule v = Verif.trouve(vehiculeDao.findById(vehiculeId), "Véhicule introuvable.");
        Maintenance m = maintenanceDao.findEnCours(vehiculeId);
        if (m == null || v.getStatut() != StatutVehicule.EN_MAINTENANCE) {
            throw new MetierException("Aucune maintenance en cours pour ce véhicule.");
        }
        LocalDate fin = dateFin == null ? LocalDate.now() : dateFin;
        if (fin.isBefore(m.getDateDebut())) {
            throw new ValidationException("dateFin", "La date de fin doit suivre la date de début (" + m.getDateDebut() + ").");
        }
        if (fin.isAfter(LocalDate.now())) {
            throw new ValidationException("dateFin", "La date de fin ne peut pas être dans le futur.");
        }
        Verif.positifOuNul(cout, "cout", "Le coût");
        m.setDateFin(fin);
        m.setCout(cout.setScale(2, RoundingMode.HALF_UP));
        maintenanceDao.update(m);
        v.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeDao.update(v);
        return m;
    }

    @Override
    public List<Maintenance> maintenancesDe(Long vehiculeId) {
        return maintenanceDao.findByVehicule(vehiculeId);
    }

    @Override
    public Map<StatutVehicule, Long> compterParStatut() {
        Map<StatutVehicule, Long> compte = new EnumMap<>(StatutVehicule.class);
        for (StatutVehicule s : StatutVehicule.values()) {
            compte.put(s, 0L);
        }
        for (Vehicule v : vehiculeDao.findAll()) {
            compte.merge(v.getStatut(), 1L, Long::sum);
        }
        return compte;
    }

    static void verifierPeriode(LocalDate debut, LocalDate fin) {
        if (debut == null) {
            throw new ValidationException("dateDebut", "La date de début est obligatoire.");
        }
        if (fin == null) {
            throw new ValidationException("dateFin", "La date de fin est obligatoire.");
        }
        if (debut.isBefore(LocalDate.now())) {
            throw new ValidationException("dateDebut", "La date de début ne peut pas être passée.");
        }
        if (fin.isBefore(debut)) {
            throw new ValidationException("dateFin", "La date de fin doit être postérieure ou égale à la date de début.");
        }
    }
}
