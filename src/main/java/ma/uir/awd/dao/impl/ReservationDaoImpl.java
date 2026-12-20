package ma.uir.awd.dao.impl;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;

public class ReservationDaoImpl extends GenericDaoImpl<Reservation, Long> implements IReservationDao {

    /** Une réservation bloque le véhicule tant qu'elle est CONFIRMEE ou CONVERTIE. */
    static final List<StatutReservation> STATUTS_ACTIFS =
            Arrays.asList(StatutReservation.CONFIRMEE, StatutReservation.CONVERTIE);

    public ReservationDaoImpl() {
        super(Reservation.class);
    }

    /** Détection de conflit (slide 17) : deux périodes se chevauchent si début1 ≤ fin2 et fin1 ≥ début2. */
    @Override
    public long countConflits(Long vehiculeId, LocalDate debut, LocalDate fin) {
        return session()
                .createQuery("select count(r) from Reservation r"
                        + " where r.vehicule.id = :vid"
                        + " and r.statut in (:actifs)"
                        + " and r.dateDebut <= :fin"
                        + " and r.dateFin >= :debut", Long.class)
                .setParameter("vid", vehiculeId)
                .setParameterList("actifs", STATUTS_ACTIFS)
                .setParameter("fin", fin)
                .setParameter("debut", debut)
                .getSingleResult();
    }

    @Override
    public List<Reservation> findByClient(Long clientId) {
        return session()
                .createQuery("select distinct r from Reservation r"
                        + " join fetch r.vehicule v join fetch v.categorie"
                        + " left join fetch r.equipements"
                        + " where r.client.id = :cid"
                        + " order by r.dateDebut desc", Reservation.class)
                .setParameter("cid", clientId)
                .getResultList();
    }

    @Override
    public List<Reservation> findByStatut(StatutReservation statut) {
        return session()
                .createQuery("select distinct r from Reservation r"
                        + " join fetch r.client join fetch r.vehicule v join fetch v.categorie"
                        + " left join fetch r.equipements"
                        + " where r.statut = :statut"
                        + " order by r.dateDebut, r.id", Reservation.class)
                .setParameter("statut", statut)
                .getResultList();
    }
}
