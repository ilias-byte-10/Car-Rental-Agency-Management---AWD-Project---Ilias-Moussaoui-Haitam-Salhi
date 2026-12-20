package ma.uir.awd.web;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.uir.awd.metier.IEquipementMetier;
import ma.uir.awd.metier.IReservationMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.util.Fabrique;
import org.apache.struts2.interceptor.validation.SkipValidation;

/**
 * Parcours client de réservation (slides 15 et 18) :
 * <ol>
 *   <li>POST reserver.action → {@link #validate()} contrôle la saisie (validation serveur) ;</li>
 *   <li>{@link #execute()} appelle IReservationMetier.reserver(...) : maintenance ? conflits ? save ;</li>
 *   <li>conflit → message sur le formulaire ; sinon redirection vers « Mes réservations ».</li>
 * </ol>
 * Le contrôleur ne connaît que l'interface IReservationMetier.
 */
public class ReservationAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IReservationMetier metier = Fabrique.reservationMetier();
    private final transient IVehiculeMetier vehiculeMetier = Fabrique.vehiculeMetier();
    private final transient IEquipementMetier equipementMetier = Fabrique.equipementMetier();

    private Long vehiculeId;
    private Long reservationId;
    private String dateDebut;
    private String dateFin;
    private List<Long> equipementIds = new ArrayList<>();

    private transient LocalDate debut;
    private transient LocalDate fin;
    private transient Vehicule vehicule;

    /** GET reservation.action?vehiculeId=…&dateDebut=…&dateFin=… : le formulaire. */
    @SkipValidation
    public String formulaire() {
        if (vehiculeId == null || getVehicule() == null) {
            flashErreur("Choisissez d'abord un véhicule dans la recherche.");
            return "recherche";
        }
        return SUCCESS;
    }

    /** Validation serveur du formulaire de réservation (appelée avant execute). */
    @Override
    public void validate() {
        if (vehiculeId == null) {
            addActionError("Véhicule manquant.");
        }
        debut = date(dateDebut, "dateDebut", "La date de début", true);
        fin = date(dateFin, "dateFin", "La date de fin", true);
        if (debut != null && fin != null && fin.isBefore(debut)) {
            addFieldError("dateFin", "La date de fin doit être postérieure ou égale à la date de début.");
        }
    }

    /** POST reserver.action. */
    @Override
    public String execute() {
        try {
            Reservation r = metier.reserver(utilisateurId(), vehiculeId, debut, fin, equipementIds);
            flash("Réservation n° " + r.getId() + " confirmée : " + r.getVehicule().getLibelle()
                    + " du " + Format.date(r.getDateDebut()) + " au " + Format.date(r.getDateFin()) + ".");
            return REDIRECTION;
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    @SkipValidation
    public String mesReservations() {
        return SUCCESS;
    }

    /** POST annuler.action : seul le client propriétaire peut annuler (contrôlé par le métier). */
    @SkipValidation
    public String annuler() {
        try {
            metier.annuler(reservationId, utilisateurId());
            flash("Réservation n° " + reservationId + " annulée.");
        } catch (MetierException e) {
            flashErreur(e.getMessage());
        }
        return REDIRECTION;
    }

    // ------------------------------------------------------------------ données des vues

    public Vehicule getVehicule() {
        if (vehicule == null && vehiculeId != null) {
            vehicule = vehiculeMetier.trouver(vehiculeId);
        }
        return vehicule;
    }

    public List<Equipement> getEquipements() {
        return equipementMetier.lister();
    }

    public List<Reservation> getReservations() {
        return metier.reservationsDe(utilisateurId());
    }

    public LocalDate getAujourdhui() {
        return LocalDate.now();
    }

    public Long getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(Long vehiculeId) { this.vehiculeId = vehiculeId; }
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
    public List<Long> getEquipementIds() { return equipementIds; }
    public void setEquipementIds(List<Long> equipementIds) { this.equipementIds = equipementIds; }
}
