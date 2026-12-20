package ma.uir.awd.model;

/** EN_COURS → TERMINEE au retour (génère la facture). « En retard » est calculé, pas stocké. */
public enum StatutLocation {
    EN_COURS("En cours"),
    TERMINEE("Terminée");

    private final String libelle;

    StatutLocation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
