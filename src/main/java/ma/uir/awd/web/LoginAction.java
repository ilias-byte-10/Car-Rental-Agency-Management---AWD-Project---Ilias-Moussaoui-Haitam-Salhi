package ma.uir.awd.web;

import ma.uir.awd.metier.IAuthMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.util.Fabrique;
import org.apache.struts2.dispatcher.SessionMap;

/**
 * Connexion / déconnexion. Le mot de passe est vérifié par IAuthMetier (BCrypt.checkpw) ;
 * la session est renouvelée à la connexion (protection contre la fixation de session).
 */
public class LoginAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IAuthMetier authMetier = Fabrique.authMetier();

    private String email;
    private String motDePasse;
    private String cible;

    /** GET connexion : affiche le formulaire (ou renvoie vers l'accueil du rôle si déjà connecté). */
    @Override
    public String execute() {
        if (utilisateur() != null) {
            cible = accueilDuRole(utilisateur().getRole());
            return REDIRECTION;
        }
        return SUCCESS;
    }

    /** POST connecter. */
    public String connecter() {
        if (vide(email)) {
            addFieldError("email", "L'e-mail est obligatoire.");
        }
        if (vide(motDePasse)) {
            addFieldError("motDePasse", "Le mot de passe est obligatoire.");
        }
        if (hasErrors()) {
            return INPUT;
        }
        Utilisateur u;
        try {
            u = authMetier.authentifier(email.trim(), motDePasse);
        } catch (MetierException e) {
            addActionError(e.getMessage());
            motDePasse = null;
            return INPUT;
        }
        String demandee = (String) session.get(RoleInterceptor.APRES_CONNEXION);
        renouvelerSession();
        UtilisateurSession us = new UtilisateurSession(u);
        session.put(UtilisateurSession.CLE, us);
        flash("Bienvenue, " + us.getNomComplet() + ".");
        cible = demandee != null && demandee.startsWith("/") && !demandee.startsWith("//")
                ? demandee : accueilDuRole(us.getRole());
        return REDIRECTION;
    }

    public String deconnecter() {
        renouvelerSession();
        flash("Vous êtes déconnecté.");
        return REDIRECTION_ACCUEIL;
    }

    private void renouvelerSession() {
        if (session instanceof SessionMap) {
            ((SessionMap) session).invalidate();
        } else {
            session.clear();
        }
    }

    public static final String REDIRECTION_ACCUEIL = "accueil";

    static String accueilDuRole(Role role) {
        switch (role) {
            case ADMIN:
                return "/admin/tableauDeBord";
            case AGENT:
                return "/agent/pickups";
            default:
                return "/client/mesReservations";
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getCible() {
        return cible;
    }
}
