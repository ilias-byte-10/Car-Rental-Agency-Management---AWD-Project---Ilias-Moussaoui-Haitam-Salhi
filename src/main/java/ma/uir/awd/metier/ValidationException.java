package ma.uir.awd.metier;

/**
 * Donnée invalide. Si {@code champ} est renseigné, la couche web affiche le message
 * sous le champ du formulaire correspondant (addFieldError) ; sinon en haut de page.
 */
public class ValidationException extends MetierException {

    private static final long serialVersionUID = 1L;

    private final String champ;

    public ValidationException(String message) {
        this(null, message);
    }

    public ValidationException(String champ, String message) {
        super(message);
        this.champ = champ;
    }

    public String getChamp() {
        return champ;
    }
}
