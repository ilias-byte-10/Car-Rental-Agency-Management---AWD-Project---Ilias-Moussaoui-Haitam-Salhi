package ma.uir.awd.web;

import java.util.List;
import ma.uir.awd.metier.IFacturationMetier;
import ma.uir.awd.model.Facture;
import ma.uir.awd.util.Fabrique;

/**
 * Factures : le client voit les siennes ; l'agent et l'administrateur voient toutes les factures.
 * Un client qui tente d'ouvrir la facture d'un autre reçoit la page « accès interdit ».
 */
public class FactureAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IFacturationMetier metier = Fabrique.facturationMetier();

    private Long id;
    private transient Facture facture;

    public String mesFactures() {
        return SUCCESS;
    }

    public String voir() {
        facture = id == null ? null : metier.trouver(id);
        if (facture == null) {
            flashErreur("Facture introuvable.");
            return "introuvable";
        }
        UtilisateurSession u = utilisateur();
        Long proprietaire = facture.getLocation().getReservation().getClient().getId();
        if (u.isClient() && !proprietaire.equals(u.getId())) {
            return INTERDIT;
        }
        return SUCCESS;
    }

    public List<Facture> getFactures() {
        return metier.facturesDe(utilisateurId());
    }

    public Facture getFacture() {
        return facture;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
