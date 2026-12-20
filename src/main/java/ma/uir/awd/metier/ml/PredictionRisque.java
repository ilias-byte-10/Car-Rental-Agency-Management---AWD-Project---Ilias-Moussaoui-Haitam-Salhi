package ma.uir.awd.metier.ml;

import java.io.Serializable;

/** Sortie du modèle, toujours affichée avec l'étiquette « Prédiction » (badge violet). */
public class PredictionRisque implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double probabilite;
    private final double seuil;

    public PredictionRisque(double probabilite, double seuil) {
        this.probabilite = probabilite;
        this.seuil = seuil;
    }

    public double getProbabilite() {
        return probabilite;
    }

    public double getSeuil() {
        return seuil;
    }

    public int getPourcentage() {
        return (int) Math.round(probabilite * 100);
    }

    /** « élevé » au-delà du seuil de décision du modèle, « modéré » au-delà de sa moitié. */
    public String getNiveau() {
        if (probabilite >= seuil) {
            return "élevé";
        }
        return probabilite >= seuil / 2 ? "modéré" : "faible";
    }

    public boolean isEleve() {
        return probabilite >= seuil;
    }

    /** Ex. « Prédiction : risque élevé (72 %) ». */
    public String getLibelle() {
        return "Prédiction : risque " + getNiveau() + " (" + getPourcentage() + " %)";
    }
}
