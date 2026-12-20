package ma.uir.awd.dao;

import java.time.LocalDate;
import java.util.List;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;

public interface IReservationDao extends IGenericDao<Reservation, Long> {

    /** Nombre de réservations actives (CONFIRMEE, CONVERTIE) du véhicule qui chevauchent [debut, fin]. */
    long countConflits(Long vehiculeId, LocalDate debut, LocalDate fin);

    List<Reservation> findByClient(Long clientId);

    /** Utilisé par l'agent : réservations CONFIRMEE à transformer en location. */
    List<Reservation> findByStatut(StatutReservation statut);
}
