package ma.uir.awd.web;

import java.util.List;
import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ml.MetriquesModele;
import ma.uir.awd.model.ModeleML;
import ma.uir.awd.util.Fabrique;

/**
 * Pilotage du ML par l'administrateur : dernières métriques face aux deux baselines,
 * historique des entraînements et bouton « Réentraîner » (le nouveau modèle remplace l'ancien en mémoire).
 */
public class ModeleMLAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IRisqueRetardMetier metier = Fabrique.risqueRetardMetier();

    @Override
    public String execute() {
        return SUCCESS;
    }

    /** POST reentrainer.action. */
    public String reentrainer() {
        try {
            MetriquesModele m = metier.entrainer();
            flash(String.format("Modèle réentraîné sur %d locations : F1 = %s (meilleure baseline : %s).",
                    m.getNbTrain() + m.getNbTest(), Format.ratio(m.getF1Modele()), Format.ratio(m.getF1Baseline())));
        } catch (MetierException e) {
            flashErreur(e.getMessage());
        }
        return REDIRECTION;
    }

    public MetriquesModele getMetriques() {
        return metier.dernieresMetriques();
    }

    public List<ModeleML> getHistorique() {
        return metier.historique();
    }

    public boolean isPret() {
        return metier.estPret();
    }
}
