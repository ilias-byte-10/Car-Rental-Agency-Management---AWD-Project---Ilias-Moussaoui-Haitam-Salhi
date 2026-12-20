package ma.uir.awd.model;

public enum BoiteVitesse {
    MANUELLE("Manuelle"),
    AUTOMATIQUE("Automatique");

    private final String libelle;

    BoiteVitesse(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
