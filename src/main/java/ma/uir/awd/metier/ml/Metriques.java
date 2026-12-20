package ma.uir.awd.metier.ml;

/** Métriques de classification binaire, classe positive = 1 (« en retard »). */
public final class Metriques {

    private Metriques() {
    }

    public static double precision(int[] reel, int[] predit) {
        int vp = 0;
        int fp = 0;
        for (int i = 0; i < reel.length; i++) {
            if (predit[i] == 1) {
                if (reel[i] == 1) {
                    vp++;
                } else {
                    fp++;
                }
            }
        }
        return vp + fp == 0 ? 0 : (double) vp / (vp + fp);
    }

    public static double rappel(int[] reel, int[] predit) {
        int vp = 0;
        int fn = 0;
        for (int i = 0; i < reel.length; i++) {
            if (reel[i] == 1) {
                if (predit[i] == 1) {
                    vp++;
                } else {
                    fn++;
                }
            }
        }
        return vp + fn == 0 ? 0 : (double) vp / (vp + fn);
    }

    public static double f1(int[] reel, int[] predit) {
        double p = precision(reel, predit);
        double r = rappel(reel, predit);
        return p + r == 0 ? 0 : 2 * p * r / (p + r);
    }

    public static double accuracy(int[] reel, int[] predit) {
        int ok = 0;
        for (int i = 0; i < reel.length; i++) {
            if (reel[i] == predit[i]) {
                ok++;
            }
        }
        return reel.length == 0 ? 0 : (double) ok / reel.length;
    }

    /** Proportion de 1 dans un vecteur de cibles. */
    public static double tauxPositifs(int[] y) {
        int n = 0;
        for (int v : y) {
            n += v;
        }
        return y.length == 0 ? 0 : (double) n / y.length;
    }
}
