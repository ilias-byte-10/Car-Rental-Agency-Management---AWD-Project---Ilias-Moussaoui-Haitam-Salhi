package ma.uir.awd.metier.ml;

import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;

/**
 * Transforme une réservation (au moment du pick-up) en vecteur de 10 variables (slide 19).
 * La catégorie est encodée en one-hot (une colonne 0/1 par catégorie).
 *
 * <p>Aucune fuite de données : l'historique du client ne compte que les locations
 * rendues <b>avant</b> la date de départ.</p>
 */
public final class ExtracteurFeatures {

    /** Les 9 variables numériques ; la 10e (catégorie) suit en one-hot. */
    public static final String[] NUMERIQUES = {
        "dureePrevue", "moisDepart", "jourSemaine", "weekend", "ageClient",
        "nbLocationsPassees", "tauxRetardClient", "nbEquipements", "delaiReservation"
    };

    /** Position de tauxRetardClient : utilisée par la baseline « client déjà en retard une fois ». */
    public static final int INDEX_TAUX_RETARD = 6;

    private ExtracteurFeatures() {
    }

    public static String[] colonnes(List<String> categories) {
        List<String> noms = new ArrayList<>(List.of(NUMERIQUES));
        for (String c : categories) {
            noms.add("categorie_" + identifiant(c));
        }
        return noms.toArray(new String[0]);
    }

    public static double[] extraire(Reservation r, LocalDate dateDepart, List<Location> historiqueClient,
                                    List<String> categories) {
        List<Location> passe = historiqueAvant(historiqueClient, dateDepart);
        long retards = passe.stream().filter(Location::isTermineeEnRetard).count();

        double[] x = new double[NUMERIQUES.length + categories.size()];
        x[0] = r.nbJours();
        x[1] = dateDepart.getMonthValue();
        x[2] = dateDepart.getDayOfWeek().getValue();
        x[3] = estWeekend(dateDepart) ? 1 : 0;
        x[4] = r.getClient().ageA(dateDepart);
        x[5] = passe.size();
        x[6] = passe.isEmpty() ? 0 : (double) retards / passe.size();
        x[7] = r.getEquipements().size();
        x[8] = Math.max(0, ChronoUnit.DAYS.between(r.getDateCreation().toLocalDate(), r.getDateDebut()));
        int idx = categories.indexOf(r.getVehicule().getCategorie().getLibelle());
        if (idx >= 0) {
            x[NUMERIQUES.length + idx] = 1;
        }
        return x;
    }

    /** Locations du client terminées strictement avant la date de départ. */
    public static List<Location> historiqueAvant(List<Location> locationsClient, LocalDate dateDepart) {
        return locationsClient.stream()
                .filter(l -> l.getDateRetourReelle() != null && l.getDateRetourReelle().isBefore(dateDepart))
                .collect(Collectors.toList());
    }

    static boolean estWeekend(LocalDate d) {
        return d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    /** « Citadine électrique » → citadine_electrique (nom de colonne sûr pour Smile). */
    static String identifiant(String libelle) {
        String sansAccents = Normalizer.normalize(libelle, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
    }
}
