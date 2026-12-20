package ma.uir.awd.dao.impl;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;
import org.hibernate.query.Query;

public class VehiculeDaoImpl extends GenericDaoImpl<Vehicule, Long> implements IVehiculeDao {

    /** Sous-requête de disponibilité : aucune réservation active ne chevauche [debut, fin]. */
    private static final String LIBRE_SUR_PERIODE =
            " and v.statut <> :maintenance"
            + " and not exists (select r.id from Reservation r"
            + "   where r.vehicule = v and r.statut in (:actifs)"
            + "   and r.dateDebut <= :fin and r.dateFin >= :debut)";

    public VehiculeDaoImpl() {
        super(Vehicule.class);
    }

    @Override
    public List<Vehicule> findAll() {
        return session()
                .createQuery("select v from Vehicule v join fetch v.categorie order by v.marque, v.modele", Vehicule.class)
                .getResultList();
    }

    /**
     * La requête est assemblée à partir de fragments constants ; les valeurs saisies par
     * l'utilisateur passent toutes par setParameter (aucune concaténation d'entrée).
     */
    @Override
    public List<Vehicule> rechercher(CritereRecherche c) {
        StringBuilder hql = new StringBuilder("select v from Vehicule v join fetch v.categorie cat where 1 = 1");
        Map<String, Object> parametres = new LinkedHashMap<>();

        if (c.getMotCle() != null && !c.getMotCle().isBlank()) {
            hql.append(" and (lower(v.marque) like :motCle or lower(v.modele) like :motCle)");
            parametres.put("motCle", "%" + c.getMotCle().trim().toLowerCase(Locale.ROOT) + "%");
        }
        if (c.getCategorieId() != null) {
            hql.append(" and cat.id = :categorieId");
            parametres.put("categorieId", c.getCategorieId());
        }
        if (c.getCarburant() != null) {
            hql.append(" and v.carburant = :carburant");
            parametres.put("carburant", c.getCarburant());
        }
        if (c.getBoite() != null) {
            hql.append(" and v.boite = :boite");
            parametres.put("boite", c.getBoite());
        }
        if (c.getNbPlacesMin() != null) {
            hql.append(" and v.nbPlaces >= :nbPlaces");
            parametres.put("nbPlaces", c.getNbPlacesMin());
        }
        if (c.getPrixMax() != null) {
            hql.append(" and v.tarifJournalier <= :prixMax");
            parametres.put("prixMax", c.getPrixMax());
        }
        if (c.avecPeriode()) {
            hql.append(LIBRE_SUR_PERIODE);
            ajouterPeriode(parametres, c.getDateDebut(), c.getDateFin());
        }
        hql.append(" order by v.tarifJournalier, v.marque, v.modele");

        Query<Vehicule> requete = session().createQuery(hql.toString(), Vehicule.class);
        parametres.forEach((nom, valeur) -> {
            if (valeur instanceof List) {
                requete.setParameterList(nom, (List<?>) valeur);
            } else {
                requete.setParameter(nom, valeur);
            }
        });
        return requete.getResultList();
    }

    @Override
    public List<Vehicule> findDisponibles(LocalDate debut, LocalDate fin) {
        return session()
                .createQuery("select v from Vehicule v join fetch v.categorie where 1 = 1" + LIBRE_SUR_PERIODE
                        + " order by v.tarifJournalier", Vehicule.class)
                .setParameter("maintenance", StatutVehicule.EN_MAINTENANCE)
                .setParameterList("actifs", ReservationDaoImpl.STATUTS_ACTIFS)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList();
    }

    private static void ajouterPeriode(Map<String, Object> parametres, LocalDate debut, LocalDate fin) {
        parametres.put("maintenance", StatutVehicule.EN_MAINTENANCE);
        parametres.put("actifs", Arrays.asList(StatutReservation.CONFIRMEE, StatutReservation.CONVERTIE));
        parametres.put("debut", debut);
        parametres.put("fin", fin);
    }
}
