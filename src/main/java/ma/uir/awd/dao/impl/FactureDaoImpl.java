package ma.uir.awd.dao.impl;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.model.Facture;

public class FactureDaoImpl extends GenericDaoImpl<Facture, Long> implements IFactureDao {

    public FactureDaoImpl() {
        super(Facture.class);
    }

    @Override
    public Facture findById(Long id) {
        if (id == null) {
            return null;
        }
        return session()
                .createQuery("select f from Facture f join fetch f.location l join fetch l.reservation r"
                        + " join fetch r.client join fetch r.vehicule v join fetch v.categorie"
                        + " left join fetch r.equipements where f.id = :id", Facture.class)
                .setParameter("id", id)
                .uniqueResultOptional()
                .orElse(null);
    }

    @Override
    public List<Facture> findByClient(Long clientId) {
        return session()
                .createQuery("select f from Facture f join fetch f.location l join fetch l.reservation r"
                        + " join fetch r.vehicule v where r.client.id = :cid"
                        + " order by f.dateEmission desc, f.id desc", Facture.class)
                .setParameter("cid", clientId)
                .getResultList();
    }

    @Override
    public Map<Integer, BigDecimal> caParMois(int annee) {
        List<Object[]> lignes = session()
                .createQuery("select month(f.dateEmission), sum(f.montantHT) from Facture f"
                        + " where year(f.dateEmission) = :annee"
                        + " group by month(f.dateEmission) order by month(f.dateEmission)", Object[].class)
                .setParameter("annee", annee)
                .getResultList();
        Map<Integer, BigDecimal> ca = new LinkedHashMap<>();
        for (Object[] ligne : lignes) {
            ca.put(((Number) ligne[0]).intValue(), (BigDecimal) ligne[1]);
        }
        return ca;
    }

    @Override
    public Map<String, BigDecimal> caParCategorie(int annee) {
        List<Object[]> lignes = session()
                .createQuery("select cat.libelle, sum(f.montantHT) from Facture f"
                        + " join f.location l join l.reservation r join r.vehicule v join v.categorie cat"
                        + " where year(f.dateEmission) = :annee"
                        + " group by cat.libelle order by sum(f.montantHT) desc", Object[].class)
                .setParameter("annee", annee)
                .getResultList();
        Map<String, BigDecimal> ca = new LinkedHashMap<>();
        for (Object[] ligne : lignes) {
            ca.put((String) ligne[0], (BigDecimal) ligne[1]);
        }
        return ca;
    }

    @Override
    public List<Integer> anneesFacturees() {
        return session()
                .createQuery("select distinct year(f.dateEmission) from Facture f order by year(f.dateEmission) desc",
                        Integer.class)
                .getResultList();
    }
}
