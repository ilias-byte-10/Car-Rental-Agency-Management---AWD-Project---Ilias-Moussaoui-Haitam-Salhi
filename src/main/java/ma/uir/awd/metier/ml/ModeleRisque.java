package ma.uir.awd.metier.ml;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import smile.classification.RandomForest;

/**
 * Ce qui est écrit dans le fichier .ser : la forêt Smile, la description des colonnes,
 * le seuil de décision et les métriques détaillées de l'évaluation.
 */
public class ModeleRisque implements Serializable {

    private static final long serialVersionUID = 1L;

    private final RandomForest foret;
    private final String[] colonnes;
    private final List<String> categories;
    private final double seuil;

    double precision;
    double rappel;
    double f1;
    double accuracy;
    double f1Majoritaire;
    double f1Regle;
    double precisionRegle;
    double rappelRegle;
    double tauxRetardTest;
    double[] importance;
    int nbArbres;

    public ModeleRisque(RandomForest foret, String[] colonnes, List<String> categories, double seuil) {
        this.foret = foret;
        this.colonnes = colonnes.clone();
        this.categories = new ArrayList<>(categories);
        this.seuil = seuil;
    }

    /** Probabilité (0..1) que la location se termine en retard. */
    public double probabiliteRetard(double[] x) {
        double[] posteriori = new double[2];
        foret.predict(JeuDeDonnees.cadre(new double[][] {x}, new int[] {0}, colonnes).get(0), posteriori);
        return posteriori[1];
    }

    public void enregistrer(Path fichier) throws IOException {
        Files.createDirectories(fichier.toAbsolutePath().getParent());
        try (OutputStream out = Files.newOutputStream(fichier); ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(this);
        }
    }

    public static ModeleRisque charger(Path fichier) throws IOException, ClassNotFoundException {
        try (InputStream in = Files.newInputStream(fichier); ObjectInputStream ois = new FluxApplicatif(in)) {
            return (ModeleRisque) ois.readObject();
        }
    }

    public List<String> getCategories() { return categories; }
    public String[] getColonnes() { return colonnes.clone(); }
    public double getSeuil() { return seuil; }
    public double getPrecision() { return precision; }
    public double getRappel() { return rappel; }
    public double getF1() { return f1; }
    public double getAccuracy() { return accuracy; }
    public double getF1Majoritaire() { return f1Majoritaire; }
    public double getF1Regle() { return f1Regle; }
    public double getPrecisionRegle() { return precisionRegle; }
    public double getRappelRegle() { return rappelRegle; }
    public double getTauxRetardTest() { return tauxRetardTest; }
    public double[] getImportance() { return importance == null ? new double[0] : importance.clone(); }
    public int getNbArbres() { return nbArbres; }

    /** Résout les classes avec le chargeur de l'application (indispensable sous Tomcat). */
    private static final class FluxApplicatif extends ObjectInputStream {

        FluxApplicatif(InputStream in) throws IOException {
            super(in);
        }

        @Override
        protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
            try {
                return Class.forName(desc.getName(), false, ModeleRisque.class.getClassLoader());
            } catch (ClassNotFoundException e) {
                return super.resolveClass(desc);
            }
        }
    }
}
