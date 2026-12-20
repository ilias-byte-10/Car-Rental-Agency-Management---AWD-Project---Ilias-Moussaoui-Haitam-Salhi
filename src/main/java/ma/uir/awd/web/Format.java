package ma.uir.awd.web;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Fonctions EL de mise en forme (déclarées dans WEB-INF/tld/format.tld, préfixe « f ») :
 * ${f:date(r.dateDebut)} → 20/12/2026, ${f:mad(facture.montantTTC)} → 2 268,00 MAD.
 * JSTL fmt:formatDate ne sait pas formater java.time, d'où ces fonctions.
 */
public final class Format {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String[] MOIS = {"janv.", "févr.", "mars", "avr.", "mai", "juin",
        "juil.", "août", "sept.", "oct.", "nov.", "déc."};

    private Format() {
    }

    public static String date(LocalDate d) {
        return d == null ? "" : DATE.format(d);
    }

    public static String dateHeure(LocalDateTime d) {
        return d == null ? "" : DATE_HEURE.format(d);
    }

    public static String mad(BigDecimal montant) {
        return montant == null ? "" : nombre(montant, "#,##0.00") + " MAD";
    }

    public static String entier(Number n) {
        return n == null ? "" : nombre(n, "#,##0");
    }

    /** 0.4231 → « 42,3 % ». */
    public static String pct(double ratio) {
        return nombre(ratio * 100, "0.0") + " %";
    }

    /** Taux stocké 0.2000 → « 20 % » ; 1.50 → « 150 % ». */
    public static String taux(BigDecimal taux) {
        return taux == null ? "" : nombre(taux.multiply(BigDecimal.valueOf(100)), "0.##") + " %";
    }

    /** Ratio 0.4231 → « 0,423 » (métriques ML). */
    public static String ratio(double r) {
        return nombre(r, "0.000");
    }

    public static String mois(int numero) {
        return numero >= 1 && numero <= 12 ? MOIS[numero - 1] : "";
    }

    private static String nombre(Object n, String motif) {
        DecimalFormatSymbols s = DecimalFormatSymbols.getInstance(Locale.FRANCE);
        s.setGroupingSeparator(' ');
        s.setDecimalSeparator(',');
        return new DecimalFormat(motif, s).format(n);
    }
}
