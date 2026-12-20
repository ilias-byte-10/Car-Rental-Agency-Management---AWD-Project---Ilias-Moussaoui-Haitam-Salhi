package ma.uir.awd.dao;

import java.util.List;
import ma.uir.awd.model.Maintenance;

public interface IMaintenanceDao extends IGenericDao<Maintenance, Long> {

    /** Historique d'un véhicule, la plus récente d'abord. */
    List<Maintenance> findByVehicule(Long vehiculeId);

    /** Maintenance en cours (dateFin vide) d'un véhicule, ou null. */
    Maintenance findEnCours(Long vehiculeId);
}
