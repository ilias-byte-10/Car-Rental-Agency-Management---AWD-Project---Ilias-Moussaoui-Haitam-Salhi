package ma.uir.awd.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import ma.uir.awd.model.Facture;

public interface IFactureDao extends IGenericDao<Facture, Long> {

    List<Facture> findByClient(Long clientId);

    /** CA hors taxes par mois (1..12) pour une année ; seuls les mois avec des factures sont présents. */
    Map<Integer, BigDecimal> caParMois(int annee);

    /** CA hors taxes par catégorie de véhicule pour une année, du plus grand au plus petit. */
    Map<String, BigDecimal> caParCategorie(int annee);

    /** Années pour lesquelles des factures existent, la plus récente d'abord. */
    List<Integer> anneesFacturees();
}
