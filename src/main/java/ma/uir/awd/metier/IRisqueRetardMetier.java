package ma.uir.awd.metier;

import java.util.List;
import ma.uir.awd.metier.ml.MetriquesModele;
import ma.uir.awd.metier.ml.PredictionRisque;
import ma.uir.awd.model.ModeleML;
import ma.uir.awd.model.Reservation;

/**
 * Composant ML : probabilité qu'une location se termine en retard, estimée au pick-up.
 * Règle : le modèle est chargé une seule fois (au démarrage ou après un réentraînement),
 * jamais réentraîné à chaque requête.
 */
public interface IRisqueRetardMetier {

    /** Charge le modèle actif depuis son fichier .ser (appelé une fois au démarrage). */
    void charger();

    boolean estPret();

    /** null si aucun modèle n'est encore entraîné. */
    PredictionRisque predire(Reservation reservation);

    /** Lit les locations terminées, entraîne, évalue face aux baselines, persiste et active le nouveau modèle. */
    MetriquesModele entrainer();

    /** Métriques du modèle actif, ou null. */
    MetriquesModele dernieresMetriques();

    List<ModeleML> historique();
}
