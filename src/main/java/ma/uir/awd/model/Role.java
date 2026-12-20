package ma.uir.awd.model;

/** Rôle d'un utilisateur : détermine le package Struts accessible (admin, agent, client). */
public enum Role {
    ADMIN("Administrateur"),
    AGENT("Agent"),
    CLIENT("Client");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
