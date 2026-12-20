package ma.uir.awd.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.util.Fabrique;

/**
 * Maintenance d'un véhicule : historique, mise en maintenance (le véhicule devient non réservable)
 * et fin de maintenance (il redevient disponible).
 */
public class MaintenanceAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IVehiculeMetier metier = Fabrique.vehiculeMetier();

    private Long vehiculeId;
    private String dateDebut;
    private String type;
    private String description;
    private String dateFin;
    private String cout;

    private transient Vehicule vehicule;

    @Override
    public String execute() {
        if (getVehicule() == null) {
            flashErreur("Véhicule introuvable.");
            return REDIRECTION;
        }
        if (vide(dateDebut)) {
            dateDebut = LocalDate.now().toString();
        }
        if (vide(dateFin)) {
            dateFin = LocalDate.now().toString();
        }
        return SUCCESS;
    }

    /** POST demarrerMaintenance.action. */
    public String demarrer() {
        if (getVehicule() == null) {
            flashErreur("Véhicule introuvable.");
            return REDIRECTION;
        }
        LocalDate debut = date(dateDebut, "dateDebut", "La date de début", true);
        if (vide(type)) {
            addFieldError("type", "Le type de maintenance est obligatoire.");
        }
        if (hasErrors()) {
            return INPUT;
        }
        Maintenance m = new Maintenance();
        m.setDateDebut(debut);
        m.setType(type);
        m.setDescription(description);
        try {
            metier.mettreEnMaintenance(vehiculeId, m);
            flash(vehicule.getLibelle() + " est en maintenance : il n'est plus réservable.");
            return REDIRECTION;
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    /** POST terminerMaintenance.action. */
    public String terminer() {
        if (getVehicule() == null) {
            flashErreur("Véhicule introuvable.");
            return REDIRECTION;
        }
        LocalDate fin = date(dateFin, "dateFin", "La date de fin", true);
        BigDecimal montant = decimal(cout, "cout", "Le coût", false);
        if (hasErrors()) {
            return INPUT;
        }
        try {
            metier.terminerMaintenance(vehiculeId, fin, montant);
            flash("Maintenance terminée : " + vehicule.getLibelle() + " est de nouveau disponible.");
            return REDIRECTION;
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    public Vehicule getVehicule() {
        if (vehicule == null && vehiculeId != null) {
            vehicule = metier.trouver(vehiculeId);
        }
        return vehicule;
    }

    public List<Maintenance> getMaintenances() {
        return metier.maintenancesDe(vehiculeId);
    }

    public Long getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(Long vehiculeId) { this.vehiculeId = vehiculeId; }
    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
    public String getCout() { return cout; }
    public void setCout(String cout) { this.cout = cout; }
}
