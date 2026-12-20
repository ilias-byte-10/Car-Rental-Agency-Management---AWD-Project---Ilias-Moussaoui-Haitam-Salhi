package ma.uir.awd.metier.ml;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ma.uir.awd.model.Location;
import smile.data.DataFrame;
import smile.data.vector.IntVector;

/**
 * Jeu de données d'entraînement construit à partir des locations terminées,
 * dans l'ordre chronologique du départ (indispensable pour le split temporel).
 */
public final class JeuDeDonnees {

    public static final String CIBLE = "y";

    private final double[][] x;
    private final int[] y;
    private final LocalDate[] dates;
    private final String[] colonnes;

    private JeuDeDonnees(double[][] x, int[] y, LocalDate[] dates, String[] colonnes) {
        this.x = x;
        this.y = y;
        this.dates = dates;
        this.colonnes = colonnes;
    }

    /** @param terminees locations terminées triées par date de départ croissante */
    public static JeuDeDonnees construire(List<Location> terminees, List<String> categories) {
        Map<Long, List<Location>> parClient = new LinkedHashMap<>();
        for (Location l : terminees) {
            parClient.computeIfAbsent(l.getReservation().getClient().getId(), k -> new ArrayList<>()).add(l);
        }
        int n = terminees.size();
        double[][] x = new double[n][];
        int[] y = new int[n];
        LocalDate[] dates = new LocalDate[n];
        for (int i = 0; i < n; i++) {
            Location l = terminees.get(i);
            List<Location> historique = parClient.get(l.getReservation().getClient().getId());
            x[i] = ExtracteurFeatures.extraire(l.getReservation(), l.getDateDepart(), historique, categories);
            y[i] = l.isTermineeEnRetard() ? 1 : 0;
            dates[i] = l.getDateDepart();
        }
        return new JeuDeDonnees(x, y, dates, ExtracteurFeatures.colonnes(categories));
    }

    /** DataFrame Smile des lignes [debut, fin) : les variables + la colonne cible entière y. */
    public DataFrame cadre(int debut, int fin) {
        return cadre(Arrays.copyOfRange(x, debut, fin), Arrays.copyOfRange(y, debut, fin), colonnes);
    }

    static DataFrame cadre(double[][] lignes, int[] cibles, String[] colonnes) {
        return DataFrame.of(lignes, colonnes).merge(IntVector.of(CIBLE, cibles));
    }

    public int taille() {
        return y.length;
    }

    public double[][] getX() {
        return x;
    }

    public int[] getY() {
        return y;
    }

    public LocalDate[] getDates() {
        return dates;
    }

    public String[] getColonnes() {
        return colonnes;
    }
}
