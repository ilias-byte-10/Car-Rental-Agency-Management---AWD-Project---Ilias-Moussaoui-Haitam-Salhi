package ma.uir.awd.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import ma.uir.awd.metier.ILocationMetier;
import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.IStatistiqueMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.ml.MetriquesModele;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.util.Fabrique;

/**
 * Tableau de bord administrateur : chiffre d'affaires (HT, factures émises) par mois et par catégorie
 * pour l'année choisie (graphiques Chart.js), état de la flotte, locations en cours et en retard.
 */
public class TableauDeBordAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IStatistiqueMetier statistiques = Fabrique.statistiqueMetier();
    private final transient IVehiculeMetier vehiculeMetier = Fabrique.vehiculeMetier();
    private final transient ILocationMetier locationMetier = Fabrique.locationMetier();
    private final transient IRisqueRetardMetier risqueMetier = Fabrique.risqueRetardMetier();

    private Integer annee;

    private transient Map<Integer, BigDecimal> caMois;
    private transient Map<String, BigDecimal> caCategories;

    @Override
    public String execute() {
        List<Integer> annees = getAnnees();
        if (annee == null || !annees.contains(annee)) {
            int courante = LocalDate.now().getYear();
            annee = annees.contains(courante) ? courante : annees.get(annees.size() - 1);
        }
        caMois = statistiques.caParMois(annee);
        caCategories = statistiques.caParCategorie(annee);
        return SUCCESS;
    }

    public List<Integer> getAnnees() {
        return statistiques.anneesDisponibles();
    }

    public Map<Integer, BigDecimal> getCaMois() {
        return caMois;
    }

    public Map<String, BigDecimal> getCaCategories() {
        return caCategories;
    }

    public BigDecimal getCaTotal() {
        return caMois.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<StatutVehicule, Long> getFlotte() {
        return vehiculeMetier.compterParStatut();
    }

    public int getNbEnCours() {
        return locationMetier.enCours().size();
    }

    public int getNbEnRetard() {
        return locationMetier.enRetard().size();
    }

    public MetriquesModele getModele() {
        return risqueMetier.dernieresMetriques();
    }

    // -------- données des graphiques, en JSON (lues par js/app.js depuis des attributs data-*)

    public String getLibellesMoisJson() {
        StringJoiner j = new StringJoiner(",", "[", "]");
        for (int m = 1; m <= 12; m++) {
            j.add(texteJson(Format.mois(m)));
        }
        return j.toString();
    }

    public String getValeursMoisJson() {
        return valeursJson(caMois.values());
    }

    public String getLibellesCategoriesJson() {
        StringJoiner j = new StringJoiner(",", "[", "]");
        caCategories.keySet().forEach(k -> j.add(texteJson(k)));
        return j.toString();
    }

    public String getValeursCategoriesJson() {
        return valeursJson(caCategories.values());
    }

    private static String valeursJson(Iterable<BigDecimal> valeurs) {
        StringJoiner j = new StringJoiner(",", "[", "]");
        valeurs.forEach(v -> j.add(v.toPlainString()));
        return j.toString();
    }

    static String texteJson(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') {
                b.append('\\').append(c);
            } else if (c < 0x20) {
                b.append(String.format("\\u%04x", (int) c));
            } else {
                b.append(c);
            }
        }
        return b.append('"').toString();
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }
}
