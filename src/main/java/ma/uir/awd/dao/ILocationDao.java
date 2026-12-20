package ma.uir.awd.dao;

import java.util.List;
import ma.uir.awd.model.Location;

public interface ILocationDao extends IGenericDao<Location, Long> {

    List<Location> findByAgent(Long agentId);

    List<Location> findEnCours();

    /** Locations terminées, de la plus ancienne à la plus récente : données d'entraînement du modèle ML. */
    List<Location> findTerminees();

    /** Historique terminé d'un client (features nbLocationsPassees, tauxRetardClient). */
    List<Location> findTermineesByClient(Long clientId);

    /** Tout l'historique, le plus récent d'abord (administrateur). */
    List<Location> findHistorique();
}
