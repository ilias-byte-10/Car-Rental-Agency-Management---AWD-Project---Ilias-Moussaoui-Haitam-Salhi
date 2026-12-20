package ma.uir.awd.metier;

/** Le véhicule est déjà réservé (CONFIRMEE ou CONVERTIE) sur une partie de la période demandée. */
public class ConflitReservationException extends MetierException {

    private static final long serialVersionUID = 1L;

    public ConflitReservationException(String message) {
        super(message);
    }
}
