package ma.uir.awd.seed;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

/**
 * Photos des modèles de la flotte, servies par l'application (src/main/webapp/img/vehicules/).
 * Ce sont des images sous licence Creative Commons issues de Wikimedia Commons (sources dans CREDITS.txt).
 * Elles sont stockées localement pour que la démo fonctionne même sans Internet.
 * Un modèle sans photo (ici le Peugeot Partner) affiche une icône.
 */
final class PhotosVehicules {

    private static final String DOSSIER = "img/vehicules/";

    private static final Set<String> DISPONIBLES = Set.of(
            "bmw-serie-3", "dacia-duster", "dacia-sandero", "fiat-500", "fiat-ducato", "hyundai-i10",
            "hyundai-tucson", "kia-picanto", "kia-sportage", "mercedes-benz-classe-c", "peugeot-208",
            "peugeot-3008", "peugeot-308", "peugeot-508", "renault-clio-5", "renault-kangoo", "renault-megane",
            "renault-trafic", "seat-leon", "skoda-octavia", "tesla-model-3", "toyota-corolla-hybride",
            "toyota-land-cruiser", "toyota-rav4-hybride", "toyota-yaris-hybride", "volkswagen-golf-8",
            "volkswagen-passat");

    private PhotosVehicules() {
    }

    /** « Renault » + « Mégane » → img/vehicules/renault-megane.jpg, ou null si aucune photo. */
    static String pour(String marque, String modele) {
        String nom = Normalizer.normalize(marque + " " + modele, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return DISPONIBLES.contains(nom) ? DOSSIER + nom + ".jpg" : null;
    }
}
