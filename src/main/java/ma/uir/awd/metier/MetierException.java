package ma.uir.awd.metier;

/** Règle métier violée. Le message est destiné à l'utilisateur (affiché tel quel par la couche web). */
public class MetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MetierException(String message) {
        super(message);
    }

    public MetierException(String message, Throwable cause) {
        super(message, cause);
    }
}
