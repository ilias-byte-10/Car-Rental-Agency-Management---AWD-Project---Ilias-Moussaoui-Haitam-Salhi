package ma.uir.awd.metier;

import java.time.LocalDate;
import java.util.List;
import ma.uir.awd.model.Reservation;

/** Réservations. Règle : refus si conflit de dates ou si le véhicule est en maintenance. */
public interface IReservationMetier {

    Reservation reserver(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin, List<Long> equipementIds);

    boolean estDisponible(Long vehiculeId, LocalDate debut, LocalDate fin);

    /** Seul le client propriétaire peut annuler, et seulement une réservation CONFIRMEE. */
    void annuler(Long reservationId, Long clientId);

    List<Reservation> reservationsDe(Long clientId);

    /** Réservations CONFIRMEE que l'agent peut transformer en location. */
    List<Reservation> aConvertir();

    Reservation trouver(Long id);
}
