package ma.uir.awd.web;

import java.math.BigDecimal;
import java.math.RoundingMode;
import ma.uir.awd.metier.IParametreMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.util.Fabrique;

/**
 * Paramètres globaux : TVA (saisie en %, stockée en ratio : 20 → 0,2000) et taux de pénalité de retard
 * (multiplicateur du tarif journalier : 1,5 = 150 % du tarif par jour de retard).
 * Les factures déjà émises gardent leur taux : seule la suite est concernée.
 */
public class ParametresAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    private final transient IParametreMetier metier = Fabrique.parametreMetier();

    private String tvaPourcent;
    private String tauxRetard;

    @Override
    public String execute() {
        Parametres p = metier.lire();
        tvaPourcent = p.getTauxTva().multiply(CENT).stripTrailingZeros().toPlainString();
        tauxRetard = p.getTauxRetard().stripTrailingZeros().toPlainString();
        return SUCCESS;
    }

    public String enregistrer() {
        BigDecimal tva = decimal(tvaPourcent, "tvaPourcent", "Le taux de TVA", true);
        BigDecimal retard = decimal(tauxRetard, "tauxRetard", "Le taux de pénalité", true);
        if (hasErrors()) {
            return INPUT;
        }
        try {
            metier.modifier(tva.divide(CENT, 4, RoundingMode.HALF_UP), retard);
            flash("Paramètres enregistrés : ils s'appliquent aux prochaines factures.");
            return REDIRECTION;
        } catch (ValidationException e) {
            if ("tauxTva".equals(e.getChamp())) {
                addFieldError("tvaPourcent", e.getMessage());
                return INPUT;
            }
            return erreur(e);
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    public String getTvaPourcent() { return tvaPourcent; }
    public void setTvaPourcent(String tvaPourcent) { this.tvaPourcent = tvaPourcent; }
    public String getTauxRetard() { return tauxRetard; }
    public void setTauxRetard(String tauxRetard) { this.tauxRetard = tauxRetard; }
}
