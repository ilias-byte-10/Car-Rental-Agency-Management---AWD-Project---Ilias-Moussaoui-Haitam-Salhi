package ma.uir.awd.metier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Tableau de bord. Règle : CA = somme HT des factures émises. */
public interface IStatistiqueMetier {

    /** Toujours 12 entrées (1 = janvier … 12 = décembre), 0 pour les mois sans facture. */
    Map<Integer, BigDecimal> caParMois(int annee);

    Map<String, BigDecimal> caParCategorie(int annee);

    List<Integer> anneesDisponibles();
}
