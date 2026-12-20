package ma.uir.awd.web;

import java.io.Serializable;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;

/**
 * Ce que la session HTTP retient de l'utilisateur connecté : jamais l'entité Hibernate
 * (détachée, non sérialisable proprement) ni le hash du mot de passe.
 */
public class UtilisateurSession implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Clé de l'attribut de session. */
    public static final String CLE = "utilisateurConnecte";

    private final Long id;
    private final String nomComplet;
    private final String email;
    private final Role role;

    public UtilisateurSession(Utilisateur u) {
        this.id = u.getId();
        this.nomComplet = u.getNomComplet();
        this.email = u.getEmail();
        this.role = u.getRole();
    }

    public Long getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public boolean isClient() {
        return role == Role.CLIENT;
    }

    public boolean isAgent() {
        return role == Role.AGENT;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
