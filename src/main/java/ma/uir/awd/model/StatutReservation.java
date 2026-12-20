package ma.uir.awd.model;

/** CONFIRMEE → CONVERTIE (pick-up) ou CONFIRMEE → ANNULEE (annulation par le client). */
public enum StatutReservation {
    CONFIRMEE("Confirmée"),
    ANNULEE("Annulée"),
    CONVERTIE("Convertie en location");

    private final String libelle;

    StatutReservation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
