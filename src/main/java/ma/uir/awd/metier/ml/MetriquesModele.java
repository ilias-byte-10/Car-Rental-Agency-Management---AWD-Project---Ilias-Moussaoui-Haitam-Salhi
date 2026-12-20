package ma.uir.awd.metier.ml;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ma.uir.awd.model.ModeleML;

/** Métriques affichées à l'administrateur : modèle face aux deux baselines, sur un test jamais vu. */
public class MetriquesModele implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ModeleML trace;
    private final ModeleRisque details;

    public MetriquesModele(ModeleML trace, ModeleRisque details) {
        this.trace = trace;
        this.details = details;
    }

    public ModeleML getTrace() { return trace; }
    public String getAlgorithme() { return trace.getAlgorithme(); }
    public LocalDateTime getEntraineLe() { return trace.getEntraineLe(); }
    public int getNbTrain() { return trace.getNbTrain(); }
    public int getNbTest() { return trace.getNbTest(); }
    public double getF1Modele() { return trace.getF1Modele(); }
    public double getF1Baseline() { return trace.getF1Baseline(); }
    public double getAccuracy() { return trace.getAccuracy(); }

    public boolean isDetailsDisponibles() { return details != null; }
    public double getPrecision() { return details == null ? 0 : details.getPrecision(); }
    public double getRappel() { return details == null ? 0 : details.getRappel(); }
    public double getF1Majoritaire() { return details == null ? 0 : details.getF1Majoritaire(); }
    public double getF1Regle() { return details == null ? 0 : details.getF1Regle(); }
    public double getPrecisionRegle() { return details == null ? 0 : details.getPrecisionRegle(); }
    public double getRappelRegle() { return details == null ? 0 : details.getRappelRegle(); }
    public double getTauxRetardTest() { return details == null ? 0 : details.getTauxRetardTest(); }
    public double getSeuil() { return details == null ? 0.5 : details.getSeuil(); }

    /** Le modèle bat-il la meilleure baseline (F1) ? */
    public boolean isMeilleurQueBaseline() {
        return trace.getF1Modele() > trace.getF1Baseline();
    }

    /** Importance des variables (Smile), regroupée : les colonnes one-hot comptent pour « categorie ». */
    public Map<String, Double> getImportances() {
        Map<String, Double> brut = new LinkedHashMap<>();
        if (details == null) {
            return brut;
        }
        String[] colonnes = details.getColonnes();
        double[] imp = details.getImportance();
        double total = 0;
        for (int i = 0; i < Math.min(colonnes.length, imp.length); i++) {
            String nom = colonnes[i].startsWith("categorie_") ? "categorie" : colonnes[i];
            brut.merge(nom, imp[i], Double::sum);
            total += imp[i];
        }
        List<Map.Entry<String, Double>> tri = new ArrayList<>(brut.entrySet());
        tri.sort(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()));
        Map<String, Double> pourcentages = new LinkedHashMap<>();
        for (Map.Entry<String, Double> e : tri) {
            pourcentages.put(e.getKey(), total == 0 ? 0 : 100 * e.getValue() / total);
        }
        return pourcentages;
    }
}
