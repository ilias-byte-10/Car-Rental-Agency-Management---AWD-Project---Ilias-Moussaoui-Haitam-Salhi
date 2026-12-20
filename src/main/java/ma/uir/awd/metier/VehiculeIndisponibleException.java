package ma.uir.awd.metier;

/** Le véhicule est en maintenance (non réservable) ou encore loué. */
public class VehiculeIndisponibleException extends MetierException {

    private static final long serialVersionUID = 1L;

    public VehiculeIndisponibleException(String message) {
        super(message);
    }
}
