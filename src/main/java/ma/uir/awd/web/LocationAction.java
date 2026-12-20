package ma.uir.awd.web;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import ma.uir.awd.metier.ILocationMetier;
import ma.uir.awd.metier.IReservationMetier;
import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ml.PredictionRisque;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.util.Fabrique;

/**
 * Comptoir de l'agent : pick-up (réservation → location, avec la prédiction du risque de retard),
 * locations en cours (retards surlignés), retour (→ facture) et historique.
 */
public class LocationAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient ILocationMetier metier = Fabrique.locationMetier();
    private final transient IReservationMetier reservationMetier = Fabrique.reservationMetier();
    private final transient IRisqueRetardMetier risqueMetier = Fabrique.risqueRetardMetier();

    private Long reservationId;
    private Long locationId;
    private Long factureId;
    private String kmDepart;
    private String carburantDepart;
    private String dateRetour;
    private String kmRetour;
    private String carburantRetour;

    private transient Reservation reservation;
    private transient Location location;
    private transient List<Reservation> aConvertir;

    // ------------------------------------------------------------------ pick-up

    /** Réservations confirmées : celles du jour (ou dépassées) à démarrer, puis les prochaines. */
    public String pickups() {
        return SUCCESS;
    }

    /** GET pickup.action?reservationId=… : formulaire avec le badge « Prédiction ». */
    public String formulairePickup() {
        if (getReservation() == null) {
            flashErreur("Réservation introuvable.");
            return REDIRECTION;
        }
        if (vide(kmDepart)) {
            kmDepart = String.valueOf(reservation.getVehicule().getKilometrage());
        }
        if (vide(carburantDepart)) {
            carburantDepart = "100";
        }
        return SUCCESS;
    }

    /** POST demarrer.action. */
    public String demarrer() {
        if (getReservation() == null) {
            flashErreur("Réservation introuvable.");
            return REDIRECTION;
        }
        Integer km = entier(kmDepart, "kmDepart", "Le kilométrage de départ", true);
        Integer carb = entier(carburantDepart, "carburantDepart", "Le niveau de carburant", true);
        if (hasErrors()) {
            return INPUT;
        }
        try {
            Location l = metier.demarrer(reservationId, utilisateurId(), km, carb);
            flash("Location n° " + l.getId() + " démarrée : " + l.getReservation().getVehicule().getLibelle()
                    + ", retour prévu le " + Format.date(l.getDateRetourPrevue()) + ".");
            return REDIRECTION;
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    // ------------------------------------------------------------------ retour

    public String enCours() {
        return SUCCESS;
    }

    public String formulaireRetour() {
        if (getLocation() == null) {
            flashErreur("Location introuvable.");
            return REDIRECTION;
        }
        if (vide(dateRetour)) {
            dateRetour = LocalDate.now().toString();
        }
        if (vide(kmRetour)) {
            kmRetour = String.valueOf(location.getKmDepart());
        }
        return SUCCESS;
    }

    /** POST enregistrerRetour.action : statuts mis à jour automatiquement et facture calculée. */
    public String enregistrerRetour() {
        if (getLocation() == null) {
            flashErreur("Location introuvable.");
            return REDIRECTION;
        }
        LocalDate date = date(dateRetour, "dateRetour", "La date de retour", true);
        Integer km = entier(kmRetour, "kmRetour", "Le kilométrage de retour", true);
        Integer carb = entier(carburantRetour, "carburantRetour", "Le niveau de carburant", true);
        if (hasErrors()) {
            return INPUT;
        }
        try {
            Facture f = metier.enregistrerRetour(locationId, date, km, carb);
            factureId = f.getId();
            flash("Retour enregistré. Facture " + f.getNumero() + " : " + Format.mad(f.getMontantTTC()) + " TTC.");
            return "facture";
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    // ------------------------------------------------------------------ consultations

    public String mesLocations() {
        return SUCCESS;
    }

    public String historique() {
        return SUCCESS;
    }

    // ------------------------------------------------------------------ données des vues

    public Reservation getReservation() {
        if (reservation == null && reservationId != null) {
            reservation = reservationMetier.trouver(reservationId);
        }
        return reservation;
    }

    public Location getLocation() {
        if (location == null && locationId != null) {
            location = metier.trouver(locationId);
        }
        return location;
    }

    /** Sortie du modèle ML pour la réservation affichée (null si aucun modèle n'est chargé). */
    public PredictionRisque getPrediction() {
        if (getReservation() == null || !risqueMetier.estPret()) {
            return null;
        }
        return risqueMetier.predire(reservation);
    }

    public boolean isModelePret() {
        return risqueMetier.estPret();
    }

    private List<Reservation> aConvertir() {
        if (aConvertir == null) {
            aConvertir = reservationMetier.aConvertir();
        }
        return aConvertir;
    }

    public List<Reservation> getPickupsDuJour() {
        LocalDate auj = LocalDate.now();
        return aConvertir().stream().filter(r -> !r.getDateDebut().isAfter(auj)).collect(Collectors.toList());
    }

    public List<Reservation> getPickupsAVenir() {
        LocalDate auj = LocalDate.now();
        return aConvertir().stream().filter(r -> r.getDateDebut().isAfter(auj)).collect(Collectors.toList());
    }

    public List<Location> getLocationsEnCours() {
        return metier.enCours();
    }

    public long getNbEnRetard() {
        return metier.enRetard().size();
    }

    public List<Location> getMesLocations() {
        return metier.locationsDe(utilisateurId());
    }

    public List<Location> getHistorique() {
        return metier.historique();
    }

    public LocalDate getAujourdhui() {
        return LocalDate.now();
    }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public Long getLocationId() { return locationId; }
    public void setLocationId(Long locationId) { this.locationId = locationId; }
    public Long getFactureId() { return factureId; }
    public String getKmDepart() { return kmDepart; }
    public void setKmDepart(String kmDepart) { this.kmDepart = kmDepart; }
    public String getCarburantDepart() { return carburantDepart; }
    public void setCarburantDepart(String carburantDepart) { this.carburantDepart = carburantDepart; }
    public String getDateRetour() { return dateRetour; }
    public void setDateRetour(String dateRetour) { this.dateRetour = dateRetour; }
    public String getKmRetour() { return kmRetour; }
    public void setKmRetour(String kmRetour) { this.kmRetour = kmRetour; }
    public String getCarburantRetour() { return carburantRetour; }
    public void setCarburantRetour(String carburantRetour) { this.carburantRetour = carburantRetour; }
}
