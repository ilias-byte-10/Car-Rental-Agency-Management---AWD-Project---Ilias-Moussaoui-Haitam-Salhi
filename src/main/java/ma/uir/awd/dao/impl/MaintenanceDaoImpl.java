package ma.uir.awd.dao.impl;

import java.util.List;
import ma.uir.awd.dao.IMaintenanceDao;
import ma.uir.awd.model.Maintenance;

public class MaintenanceDaoImpl extends GenericDaoImpl<Maintenance, Long> implements IMaintenanceDao {

    public MaintenanceDaoImpl() {
        super(Maintenance.class);
    }

    @Override
    public List<Maintenance> findByVehicule(Long vehiculeId) {
        return session()
                .createQuery("from Maintenance m where m.vehicule.id = :vid order by m.dateDebut desc, m.id desc",
                        Maintenance.class)
                .setParameter("vid", vehiculeId)
                .getResultList();
    }

    @Override
    public Maintenance findEnCours(Long vehiculeId) {
        return session()
                .createQuery("from Maintenance m where m.vehicule.id = :vid and m.dateFin is null order by m.dateDebut desc",
                        Maintenance.class)
                .setParameter("vid", vehiculeId)
                .setMaxResults(1)
                .uniqueResultOptional()
                .orElse(null);
    }
}
