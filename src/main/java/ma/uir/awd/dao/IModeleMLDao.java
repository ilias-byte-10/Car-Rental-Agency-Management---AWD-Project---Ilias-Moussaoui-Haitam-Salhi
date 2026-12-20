package ma.uir.awd.dao;

import java.util.List;
import ma.uir.awd.model.ModeleML;

public interface IModeleMLDao extends IGenericDao<ModeleML, Long> {

    /** Le modèle actif, ou null. */
    ModeleML findActif();

    /** Tous les entraînements, le plus récent d'abord. */
    List<ModeleML> findHistorique();
}
