package ma.uir.awd.model;

/**
 * DISPONIBLE → LOUE au pick-up (automatique), LOUE → DISPONIBLE au retour (automatique),
 * DISPONIBLE ⇄ EN_MAINTENANCE à la main (un véhicule en maintenance n'est pas réservable).
 */
public enum StatutVehicule {
    DISPONIBLE("Disponible"),
    LOUE("Loué"),
    EN_MAINTENANCE("En maintenance");

    private final String libelle;

    StatutVehicule(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
