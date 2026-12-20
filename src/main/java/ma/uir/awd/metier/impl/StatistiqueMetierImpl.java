package ma.uir.awd.metier.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.metier.IStatistiqueMetier;

public class StatistiqueMetierImpl implements IStatistiqueMetier {

    private final IFactureDao factureDao;

    public StatistiqueMetierImpl(IFactureDao factureDao) {
        this.factureDao = factureDao;
    }

    @Override
    public Map<Integer, BigDecimal> caParMois(int annee) {
        Map<Integer, BigDecimal> brut = factureDao.caParMois(annee);
        Map<Integer, BigDecimal> complet = new LinkedHashMap<>();
        for (int mois = 1; mois <= 12; mois++) {
            complet.put(mois, brut.getOrDefault(mois, BigDecimal.ZERO));
        }
        return complet;
    }

    @Override
    public Map<String, BigDecimal> caParCategorie(int annee) {
        return factureDao.caParCategorie(annee);
    }

    @Override
    public List<Integer> anneesDisponibles() {
        List<Integer> annees = factureDao.anneesFacturees();
        return annees.isEmpty() ? Collections.singletonList(LocalDate.now().getYear()) : annees;
    }
}
