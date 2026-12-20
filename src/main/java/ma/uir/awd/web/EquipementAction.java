package ma.uir.awd.web;

import java.math.BigDecimal;
import java.util.List;
import ma.uir.awd.metier.IEquipementMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.util.Fabrique;

/** CRUD des équipements en option (libellé unique, prix journalier > 0). */
public class EquipementAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IEquipementMetier metier = Fabrique.equipementMetier();

    private Long id;
    private String libelle;
    private String prixJournalier;

    @Override
    public String execute() {
        if (id != null) {
            Equipement e = metier.trouver(id);
            if (e == null) {
                id = null;
            } else {
                libelle = e.getLibelle();
                prixJournalier = e.getPrixJournalier().toPlainString();
            }
        }
        return SUCCESS;
    }

    public String enregistrer() {
        BigDecimal prix = decimal(prixJournalier, "prixJournalier", "Le prix journalier", true);
        if (hasErrors()) {
            return INPUT;
        }
        Equipement e = new Equipement();
        e.setId(id);
        e.setLibelle(libelle);
        e.setPrixJournalier(prix);
        try {
            metier.enregistrer(e);
            flash("Équipement « " + e.getLibelle().trim() + " » enregistré.");
            return REDIRECTION;
        } catch (MetierException ex) {
            return erreur(ex);
        }
    }

    public String supprimer() {
        try {
            metier.supprimer(id);
            flash("Équipement supprimé.");
        } catch (MetierException ex) {
            flashErreur(ex.getMessage());
        }
        return REDIRECTION;
    }

    public List<Equipement> getEquipements() {
        return metier.lister();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public String getPrixJournalier() { return prixJournalier; }
    public void setPrixJournalier(String prixJournalier) { this.prixJournalier = prixJournalier; }
}
