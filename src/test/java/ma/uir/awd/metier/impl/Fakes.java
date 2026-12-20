package ma.uir.awd.metier.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import ma.uir.awd.dao.ICategorieDao;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.dao.IGenericDao;
import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IMaintenanceDao;
import ma.uir.awd.dao.IParametresDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;

/**
 * DAO en mémoire pour tester le métier sans base de données : c'est possible parce que
 * le métier ne dépend que des interfaces IXxxDao.
 */
final class Fakes {

    private Fakes() {
    }

    abstract static class DaoMemoire<T> implements IGenericDao<T, Long> {
        final Map<Long, T> donnees = new LinkedHashMap<>();
        private final Function<T, Long> lireId;
        private final BiConsumer<T, Long> ecrireId;
        private long sequence = 1;

        DaoMemoire(Function<T, Long> lireId, BiConsumer<T, Long> ecrireId) {
            this.lireId = lireId;
            this.ecrireId = ecrireId;
        }

        @Override
        public T save(T e) {
            if (lireId.apply(e) == null) {
                ecrireId.accept(e, sequence++);
            }
            donnees.put(lireId.apply(e), e);
            return e;
        }

        @Override
        public T update(T e) {
            donnees.put(lireId.apply(e), e);
            return e;
        }

        @Override
        public void delete(T e) {
            donnees.remove(lireId.apply(e));
        }

        @Override
        public T findById(Long id) {
            return donnees.get(id);
        }

        @Override
        public List<T> findAll() {
            return new ArrayList<>(donnees.values());
        }
    }

    static class UtilisateurDao extends DaoMemoire<Utilisateur> implements IUtilisateurDao {
        UtilisateurDao() {
            super(Utilisateur::getId, Utilisateur::setId);
        }

        @Override
        public Utilisateur findByEmail(String email) {
            return donnees.values().stream().filter(u -> u.getEmail().equalsIgnoreCase(email.trim())).findFirst().orElse(null);
        }
    }

    static class CategorieDao extends DaoMemoire<Categorie> implements ICategorieDao {
        CategorieDao() {
            super(Categorie::getId, Categorie::setId);
        }
    }

    static class VehiculeDao extends DaoMemoire<Vehicule> implements IVehiculeDao {
        VehiculeDao() {
            super(Vehicule::getId, Vehicule::setId);
        }

        @Override
        public List<Vehicule> rechercher(CritereRecherche c) {
            return findAll();
        }

        @Override
        public List<Vehicule> findDisponibles(LocalDate debut, LocalDate fin) {
            return findAll();
        }
    }

    static class MaintenanceDao extends DaoMemoire<Maintenance> implements IMaintenanceDao {
        MaintenanceDao() {
            super(Maintenance::getId, Maintenance::setId);
        }

        @Override
        public List<Maintenance> findByVehicule(Long vehiculeId) {
            return donnees.values().stream().filter(m -> m.getVehicule().getId().equals(vehiculeId)).collect(Collectors.toList());
        }

        @Override
        public Maintenance findEnCours(Long vehiculeId) {
            return findByVehicule(vehiculeId).stream().filter(Maintenance::isEnCours).findFirst().orElse(null);
        }
    }

    static class EquipementDao extends DaoMemoire<Equipement> implements IEquipementDao {
        EquipementDao() {
            super(Equipement::getId, Equipement::setId);
        }

        @Override
        public List<Equipement> findByIds(Collection<Long> ids) {
            if (ids == null) {
                return new ArrayList<>();
            }
            return donnees.values().stream().filter(e -> ids.contains(e.getId())).collect(Collectors.toList());
        }
    }

    /** Même règle de chevauchement que la requête HQL de ReservationDaoImpl. */
    static class ReservationDao extends DaoMemoire<Reservation> implements IReservationDao {
        ReservationDao() {
            super(Reservation::getId, Reservation::setId);
        }

        @Override
        public long countConflits(Long vehiculeId, LocalDate debut, LocalDate fin) {
            return donnees.values().stream()
                    .filter(r -> r.getVehicule().getId().equals(vehiculeId))
                    .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE || r.getStatut() == StatutReservation.CONVERTIE)
                    .filter(r -> !r.getDateDebut().isAfter(fin) && !r.getDateFin().isBefore(debut))
                    .count();
        }

        @Override
        public List<Reservation> findByClient(Long clientId) {
            return donnees.values().stream().filter(r -> r.getClient().getId().equals(clientId)).collect(Collectors.toList());
        }

        @Override
        public List<Reservation> findByStatut(StatutReservation statut) {
            return donnees.values().stream().filter(r -> r.getStatut() == statut).collect(Collectors.toList());
        }
    }

    static class LocationDao extends DaoMemoire<Location> implements ILocationDao {
        LocationDao() {
            super(Location::getId, Location::setId);
        }

        @Override
        public List<Location> findByAgent(Long agentId) {
            return donnees.values().stream().filter(l -> l.getAgent().getId().equals(agentId)).collect(Collectors.toList());
        }

        @Override
        public List<Location> findEnCours() {
            return donnees.values().stream().filter(l -> l.getStatut() == StatutLocation.EN_COURS).collect(Collectors.toList());
        }

        @Override
        public List<Location> findTerminees() {
            return donnees.values().stream().filter(l -> l.getStatut() == StatutLocation.TERMINEE).collect(Collectors.toList());
        }

        @Override
        public List<Location> findTermineesByClient(Long clientId) {
            return findTerminees().stream().filter(l -> l.getReservation().getClient().getId().equals(clientId))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Location> findHistorique() {
            return findAll();
        }
    }

    static class FactureDao extends DaoMemoire<Facture> implements IFactureDao {
        FactureDao() {
            super(Facture::getId, Facture::setId);
        }

        @Override
        public List<Facture> findByClient(Long clientId) {
            return donnees.values().stream()
                    .filter(f -> f.getLocation().getReservation().getClient().getId().equals(clientId))
                    .collect(Collectors.toList());
        }

        @Override
        public Map<Integer, BigDecimal> caParMois(int annee) {
            Map<Integer, BigDecimal> ca = new LinkedHashMap<>();
            for (Facture f : donnees.values()) {
                if (f.getDateEmission().getYear() == annee) {
                    ca.merge(f.getDateEmission().getMonthValue(), f.getMontantHT(), BigDecimal::add);
                }
            }
            return ca;
        }

        @Override
        public Map<String, BigDecimal> caParCategorie(int annee) {
            return new LinkedHashMap<>();
        }

        @Override
        public List<Integer> anneesFacturees() {
            return new ArrayList<>();
        }
    }

    static class ParametresDao extends DaoMemoire<Parametres> implements IParametresDao {
        ParametresDao() {
            super(Parametres::getId, Parametres::setId);
        }

        @Override
        public Parametres getParametres() {
            return donnees.values().stream().findFirst().orElse(null);
        }
    }
}
