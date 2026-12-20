package ma.uir.awd.web;

import com.opensymphony.xwork2.ActionSupport;

/**
 * Page d'accueil publique. Volontairement sans accès à la base : elle s'affiche même si MySQL
 * est arrêté (et reste testable unitairement, cf. AccueilActionTest).
 */
public class AccueilAction extends ActionSupport {

    private static final long serialVersionUID = 1L;

    private String message;

    @Override
    public String execute() {
        message = "Louez le bon véhicule, au bon prix, en quelques clics.";
        return SUCCESS;
    }

    public String getMessage() {
        return message;
    }
}
