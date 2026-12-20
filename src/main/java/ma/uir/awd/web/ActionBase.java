package ma.uir.awd.web;

import com.opensymphony.xwork2.ActionSupport;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import org.apache.struts2.action.SessionAware;

/**
 * Socle des actions : accès à l'utilisateur connecté, messages « flash » (survivent à une redirection)
 * et lecture des champs de formulaire avec validation serveur.
 *
 * <p>Les dates et nombres saisis arrivent en String et sont convertis ici : une saisie invalide
 * devient une erreur de champ lisible, jamais une exception.</p>
 */
public abstract class ActionBase extends ActionSupport implements SessionAware {

    private static final long serialVersionUID = 1L;

    public static final String INTERDIT = "interdit";
    public static final String REDIRECTION = "redirection";

    protected Map<String, Object> session;

    @Override
    public void withSession(Map<String, Object> session) {
        this.session = session;
    }

    /** Jeton anti-CSRF : vérifié par CsrfInterceptor, ignoré ici. */
    public void setCsrf(String csrf) {
        // rien : le paramètre est consommé par l'intercepteur
    }

    protected UtilisateurSession utilisateur() {
        return session == null ? null : (UtilisateurSession) session.get(UtilisateurSession.CLE);
    }

    protected Long utilisateurId() {
        UtilisateurSession u = utilisateur();
        return u == null ? null : u.getId();
    }

    // ------------------------------------------------------------------ messages flash

    protected void flash(String message) {
        session.put("flash", message);
    }

    protected void flashErreur(String message) {
        session.put("flashErreur", message);
    }

    /** Erreur métier → erreur de champ si le champ est connu, sinon erreur générale. */
    protected String erreur(MetierException e) {
        if (e instanceof ValidationException && ((ValidationException) e).getChamp() != null) {
            addFieldError(((ValidationException) e).getChamp(), e.getMessage());
        } else {
            addActionError(e.getMessage());
        }
        return INPUT;
    }

    // ------------------------------------------------------------------ lecture des champs

    protected static boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }

    protected LocalDate date(String valeur, String champ, String libelle, boolean obligatoire) {
        if (vide(valeur)) {
            if (obligatoire) {
                addFieldError(champ, libelle + " est obligatoire.");
            }
            return null;
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (DateTimeParseException e) {
            addFieldError(champ, libelle + " n'est pas une date valide (aaaa-mm-jj).");
            return null;
        }
    }

    protected Integer entier(String valeur, String champ, String libelle, boolean obligatoire) {
        if (vide(valeur)) {
            if (obligatoire) {
                addFieldError(champ, libelle + " est obligatoire.");
            }
            return null;
        }
        try {
            return Integer.valueOf(valeur.trim().replace(" ", ""));
        } catch (NumberFormatException e) {
            addFieldError(champ, libelle + " doit être un nombre entier.");
            return null;
        }
    }

    protected BigDecimal decimal(String valeur, String champ, String libelle, boolean obligatoire) {
        if (vide(valeur)) {
            if (obligatoire) {
                addFieldError(champ, libelle + " est obligatoire.");
            }
            return null;
        }
        try {
            return new BigDecimal(valeur.trim().replace(" ", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            addFieldError(champ, libelle + " doit être un nombre (ex. 350 ou 350,50).");
            return null;
        }
    }

    protected <E extends Enum<E>> E enumeration(Class<E> type, String valeur, String champ, String libelle) {
        if (vide(valeur)) {
            addFieldError(champ, libelle + " est obligatoire.");
            return null;
        }
        try {
            return Enum.valueOf(type, valeur.trim());
        } catch (IllegalArgumentException e) {
            addFieldError(champ, libelle + " : valeur inconnue.");
            return null;
        }
    }

    protected static String nettoyer(String s) {
        return s == null ? null : s.trim();
    }
}
