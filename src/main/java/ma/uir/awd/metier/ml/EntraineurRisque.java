package ma.uir.awd.metier.ml;

import java.util.Arrays;
import java.util.List;
import java.util.stream.LongStream;
import smile.base.cart.SplitRule;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.formula.Formula;

/**
 * Entraînement et évaluation (slide 20, étapes 3 à 5), sans accès à la base :
 * <ol>
 *   <li>split temporel 80 / 20 : le test porte sur les départs les plus récents ;</li>
 *   <li>le seuil de décision est choisi sur une validation interne (les 20 % les plus récents du train),
 *       jamais sur le test ;</li>
 *   <li>Random Forest réentraînée sur tout le train, puis évaluée une seule fois sur le test ;</li>
 *   <li>comparaison avec deux baselines : classe majoritaire et règle « client déjà en retard une fois ».</li>
 * </ol>
 */
public final class EntraineurRisque {

    public static final double PART_TRAIN = 0.8;
    private static final long GRAINE = 42L;

    private EntraineurRisque() {
    }

    /** Résultat : le modèle (avec ses métriques) et la taille des deux jeux. */
    public static final class Resultat {
        private final ModeleRisque modele;
        private final int nbTrain;
        private final int nbTest;

        Resultat(ModeleRisque modele, int nbTrain, int nbTest) {
            this.modele = modele;
            this.nbTrain = nbTrain;
            this.nbTest = nbTest;
        }

        public ModeleRisque getModele() { return modele; }
        public int getNbTrain() { return nbTrain; }
        public int getNbTest() { return nbTest; }
    }

    public static Resultat entrainer(JeuDeDonnees jd, List<String> categories, int nbArbres) {
        int n = jd.taille();
        int nTrain = (int) Math.round(n * PART_TRAIN);
        int[] y = jd.getY();
        int[] yTrain = Arrays.copyOfRange(y, 0, nTrain);
        int[] yTest = Arrays.copyOfRange(y, nTrain, n);
        int positifsTrain = Arrays.stream(yTrain).sum();
        if (positifsTrain == 0 || positifsTrain == nTrain || yTest.length == 0) {
            throw new IllegalArgumentException("Le jeu d'entraînement doit contenir des locations à l'heure et en retard.");
        }

        // 1) Seuil de décision choisi sur une validation interne au train
        int nFit = (int) Math.round(nTrain * PART_TRAIN);
        double seuil = 0.5;
        int[] yFit = Arrays.copyOfRange(y, 0, nFit);
        int positifsFit = Arrays.stream(yFit).sum();
        if (positifsFit > 0 && positifsFit < nFit) {
            RandomForest foretValidation = foret(jd.cadre(0, nFit), nbArbres, yFit);
            double[] pValidation = probabilites(foretValidation, jd.cadre(nFit, nTrain));
            seuil = meilleurSeuil(pValidation, Arrays.copyOfRange(y, nFit, nTrain));
        }

        // 2) Modèle final sur tout le train
        RandomForest foret = foret(jd.cadre(0, nTrain), nbArbres, yTrain);
        ModeleRisque modele = new ModeleRisque(foret, jd.getColonnes(), categories, seuil);

        // 3) Évaluation unique sur le test
        double[] pTest = probabilites(foret, jd.cadre(nTrain, n));
        int[] predits = seuiller(pTest, seuil);
        modele.precision = Metriques.precision(yTest, predits);
        modele.rappel = Metriques.rappel(yTest, predits);
        modele.f1 = Metriques.f1(yTest, predits);
        modele.accuracy = Metriques.accuracy(yTest, predits);
        modele.tauxRetardTest = Metriques.tauxPositifs(yTest);

        // 4) Baselines
        int majoritaire = 2 * positifsTrain > nTrain ? 1 : 0;
        int[] predMajoritaire = new int[yTest.length];
        Arrays.fill(predMajoritaire, majoritaire);
        modele.f1Majoritaire = Metriques.f1(yTest, predMajoritaire);

        int[] predRegle = new int[yTest.length];
        double[][] x = jd.getX();
        for (int i = 0; i < yTest.length; i++) {
            predRegle[i] = x[nTrain + i][ExtracteurFeatures.INDEX_TAUX_RETARD] > 0 ? 1 : 0;
        }
        modele.f1Regle = Metriques.f1(yTest, predRegle);
        modele.precisionRegle = Metriques.precision(yTest, predRegle);
        modele.rappelRegle = Metriques.rappel(yTest, predRegle);

        modele.importance = foret.importance();
        modele.nbArbres = nbArbres;
        return new Resultat(modele, nTrain, n - nTrain);
    }

    static RandomForest foret(DataFrame donnees, int nbArbres, int[] y) {
        int nbVariables = donnees.ncol() - 1;
        int mtry = Math.max(1, (int) Math.floor(Math.sqrt(nbVariables)));
        int n = donnees.nrow();
        int positifs = Arrays.stream(y).sum();
        // Pondération des classes : la classe « retard » est minoritaire
        int poidsRetard = Math.max(1, (int) Math.round((double) (n - positifs) / Math.max(1, positifs) / 2));
        return RandomForest.fit(Formula.lhs(JeuDeDonnees.CIBLE), donnees,
                nbArbres, mtry, SplitRule.GINI,
                12,                 // profondeur maximale
                Math.max(8, n / 5), // nombre maximal de feuilles
                5,                  // taille minimale d'une feuille
                1.0,                // tirage bootstrap
                new int[] {1, poidsRetard},
                LongStream.range(GRAINE, GRAINE + nbArbres));
    }

    static double[] probabilites(RandomForest foret, DataFrame donnees) {
        double[] p = new double[donnees.nrow()];
        double[] posteriori = new double[2];
        for (int i = 0; i < p.length; i++) {
            foret.predict(donnees.get(i), posteriori);
            p[i] = posteriori[1];
        }
        return p;
    }

    static int[] seuiller(double[] p, double seuil) {
        int[] pred = new int[p.length];
        for (int i = 0; i < p.length; i++) {
            pred[i] = p[i] >= seuil ? 1 : 0;
        }
        return pred;
    }

    /** Seuil qui maximise le F1 ; à égalité, le plus proche de 0,5. */
    static double meilleurSeuil(double[] p, int[] y) {
        double meilleur = 0.5;
        double meilleurF1 = -1;
        for (int k = 4; k <= 76; k++) {
            double s = k / 80.0;
            double f1 = Metriques.f1(y, seuiller(p, s));
            if (f1 > meilleurF1 + 1e-9 || (Math.abs(f1 - meilleurF1) <= 1e-9 && Math.abs(s - 0.5) < Math.abs(meilleur - 0.5))) {
                meilleurF1 = f1;
                meilleur = s;
            }
        }
        return meilleur;
    }
}
