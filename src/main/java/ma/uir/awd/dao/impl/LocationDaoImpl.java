package ma.uir.awd.dao.impl;

import java.util.List;
import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.StatutLocation;

public class LocationDaoImpl extends GenericDaoImpl<Location, Long> implements ILocationDao {

    /** Charge en une requête tout ce que les écrans et le modèle ML lisent (évite le N+1). */
    private static final String SELECT_COMPLET = "select distinct l from Location l"
            + " join fetch l.reservation r"
            + " join fetch r.client c"
            + " join fetch r.vehicule v"
            + " join fetch v.categorie"
            + " join fetch l.agent"
            + " left join fetch r.equipements"
            + " left join fetch l.facture";

    public LocationDaoImpl() {
        super(Location.class);
    }

    @Override
    public List<Location> findByAgent(Long agentId) {
        return session()
                .createQuery(SELECT_COMPLET + " where l.agent.id = :aid order by l.dateDepart desc, l.id desc", Location.class)
                .setParameter("aid", agentId)
                .getResultList();
    }

    @Override
    public List<Location> findEnCours() {
        return session()
                .createQuery(SELECT_COMPLET + " where l.statut = :statut order by l.dateRetourPrevue, l.id", Location.class)
                .setParameter("statut", StatutLocation.EN_COURS)
                .getResultList();
    }

    @Override
    public List<Location> findTerminees() {
        return session()
                .createQuery(SELECT_COMPLET + " where l.statut = :statut order by l.dateDepart, l.id", Location.class)
                .setParameter("statut", StatutLocation.TERMINEE)
                .getResultList();
    }

    @Override
    public List<Location> findTermineesByClient(Long clientId) {
        return session()
                .createQuery(SELECT_COMPLET + " where l.statut = :statut and c.id = :cid order by l.dateDepart, l.id",
                        Location.class)
                .setParameter("statut", StatutLocation.TERMINEE)
                .setParameter("cid", clientId)
                .getResultList();
    }

    @Override
    public List<Location> findHistorique() {
        return session()
                .createQuery(SELECT_COMPLET + " order by l.dateDepart desc, l.id desc", Location.class)
                .getResultList();
    }
}
