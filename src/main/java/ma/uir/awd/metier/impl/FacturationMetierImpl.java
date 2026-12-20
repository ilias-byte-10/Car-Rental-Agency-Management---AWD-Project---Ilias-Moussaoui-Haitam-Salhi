package ma.uir.awd.metier.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.dao.IParametresDao;
import ma.uir.awd.metier.IFacturationMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.Reservation;

public class FacturationMetierImpl implements IFacturationMetier {

    private final IParametresDao parametresDao;
    private final IFactureDao factureDao;

    public FacturationMetierImpl(IParametresDao parametresDao, IFactureDao factureDao) {
        this.parametresDao = parametresDao;
        this.factureDao = factureDao;
    }

    @Override
    public Facture calculer(Location location) {
        Parametres p = parametresDao.getParametres();
        if (p == null) {
            p = ParametreMetierImpl.parDefaut();
        }
        return calculer(location, p.getTauxTva(), p.getTauxRetard());
    }

    /**
     * Le calcul de la slide 17, sans accès à la base (réutilisé par le générateur de données) :
     * <pre>
     * nbJours   = jours(départ → retour prévu), min 1
     * location  = nbJours × tarifJournalier
     * options   = nbJours × Σ prixJournalier des équipements
     * retard    = jours(retour prévu → retour réel), min 0
     * pénalités = retard × tarifJournalier × tauxRetard
     * HT = location + options + pénalités ; TVA = HT × tauxTva ; TTC = HT + TVA
     * </pre>
     */
    public static Facture calculer(Location l, BigDecimal tauxTva, BigDecimal tauxRetard) {
        if (l.getDateRetourReelle() == null) {
            throw new MetierException("La facture ne peut être calculée qu'après le retour du véhicule.");
        }
        Reservation r = l.getReservation();
        BigDecimal tarif = r.getVehicule().getTarifJournalier();

        long nbJours = Math.max(1, ChronoUnit.DAYS.between(l.getDateDepart(), l.getDateRetourPrevue()));
        long joursRetard = Math.max(0, ChronoUnit.DAYS.between(l.getDateRetourPrevue(), l.getDateRetourReelle()));

        BigDecimal sommeOptions = r.getEquipements().stream()
                .map(Equipement::getPrixJournalier)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal montantLocation = arrondi(tarif.multiply(BigDecimal.valueOf(nbJours)));
        BigDecimal montantOptions = arrondi(sommeOptions.multiply(BigDecimal.valueOf(nbJours)));
        BigDecimal penalites = arrondi(tarif.multiply(BigDecimal.valueOf(joursRetard)).multiply(tauxRetard));
        BigDecimal ht = montantLocation.add(montantOptions).add(penalites);
        BigDecimal tva = arrondi(ht.multiply(tauxTva));

        Facture f = new Facture();
        f.setLocation(l);
        f.setDateEmission(l.getDateRetourReelle());
        f.setNumero(numero(l.getDateRetourReelle(), l.getId()));
        f.setNbJours((int) nbJours);
        f.setJoursRetard((int) joursRetard);
        f.setMontantLocation(montantLocation);
        f.setMontantOptions(montantOptions);
        f.setPenalites(penalites);
        f.setMontantHT(ht);
        f.setTauxTva(tauxTva.setScale(4, RoundingMode.HALF_UP));
        f.setMontantTva(tva);
        f.setMontantTTC(ht.add(tva));
        return f;
    }

    /** Numéro unique car une location a au plus une facture : F-2026-000123. */
    static String numero(LocalDate emission, Long locationId) {
        long suffixe = locationId != null ? locationId : System.nanoTime() % 1_000_000;
        return String.format("F-%d-%06d", emission.getYear(), suffixe);
    }

    private static BigDecimal arrondi(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public List<Facture> facturesDe(Long clientId) {
        return factureDao.findByClient(clientId);
    }

    @Override
    public Facture trouver(Long id) {
        return factureDao.findById(id);
    }
}
