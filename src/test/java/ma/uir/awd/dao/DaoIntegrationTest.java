package ma.uir.awd.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ma.uir.awd.dao.impl.CategorieDaoImpl;
import ma.uir.awd.dao.impl.EquipementDaoImpl;
import ma.uir.awd.dao.impl.FactureDaoImpl;
import ma.uir.awd.dao.impl.LocationDaoImpl;
import ma.uir.awd.dao.impl.MaintenanceDaoImpl;
import ma.uir.awd.dao.impl.ReservationDaoImpl;
import ma.uir.awd.dao.impl.UtilisateurDaoImpl;
import ma.uir.awd.dao.impl.VehiculeDaoImpl;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.BoiteVitesse;
import ma.uir.awd.model.Carburant;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.util.HibernateUtil;
import ma.uir.awd.util.Tx;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Tests des DAO sur la base car_rental_test (tables créées par Hibernate, supprimées à la fin).
 * Vérifie le mapping (héritage JOINED, one-to-many, many-to-many) et les requêtes HQL paramétrées.
 */
class DaoIntegrationTest {

    private static final LocalDate J = LocalDate.of(2030, 3, 10);

    private static final IUtilisateurDao utilisateurDao = new UtilisateurDaoImpl();
    private static final ICategorieDao categorieDao = new CategorieDaoImpl();
    private static final IVehiculeDao vehiculeDao = new VehiculeDaoImpl();
    private static final IMaintenanceDao maintenanceDao = new MaintenanceDaoImpl();
    private static final IEquipementDao equipementDao = new EquipementDaoImpl();
    private static final IReservationDao reservationDao = new ReservationDaoImpl();
    private static final ILocationDao locationDao = new LocationDaoImpl();
    private static final IFactureDao factureDao = new FactureDaoImpl();

    private static Long clientId;
    private static Long agentId;
    private static Long suvId;
    private static Long citadineId;
    private static Long gpsId;
    private static Long siegeId;

    @BeforeAll
    static void preparer() {
        assumeTrue(BaseMySql.serveurDisponible(), "MySQL injoignable : tests DAO ignorés");
        HibernateUtil.configurer(Map.of(
                "hibernate.connection.url", BaseMySql.url("car_rental_test"),
                "hibernate.connection.username", BaseMySql.UTILISATEUR,
                "hibernate.connection.password", BaseMySql.MOT_DE_PASSE,
                "hibernate.hbm2ddl.auto", "create-drop"));

        Tx.run(() -> {
            Categorie suv = categorie("SUV");
            Categorie citadine = categorie("Citadine");
            Vehicule duster = vehicule("Dacia", "Duster", "11111-A-1", "400", suv);
            Vehicule clio = vehicule("Renault", "Clio", "22222-B-2", "300", citadine);
            Equipement gps = equipement("GPS", "30");
            Equipement siege = equipement("Siège enfant", "25");

            Client c = new Client();
            c.setNom("Alaoui");
            c.setPrenom("Sara");
            c.setEmail("sara@test.ma");
            c.setMotDePasseHash("$2a$10$hash");
            c.setCreeLe(LocalDateTime.now());
            c.setDateNaissance(LocalDate.of(1995, 5, 5));
            utilisateurDao.save(c);

            Agent a = new Agent();
            a.setNom("Benali");
            a.setPrenom("Yassine");
            a.setEmail("agent@test.ma");
            a.setMatricule("AG-001");
            a.setMotDePasseHash("$2a$10$hash");
            a.setCreeLe(LocalDateTime.now());
            utilisateurDao.save(a);

            // Réservation active du Duster du 10 au 13 mars, avec GPS + siège (many-to-many)
            Reservation r = reservation(c, duster, J, J.plusDays(3), StatutReservation.CONFIRMEE);
            r.getEquipements().add(gps);
            r.getEquipements().add(siege);
            // Réservation ANNULEE sur la Clio : ne doit pas bloquer
            reservation(c, clio, J, J.plusDays(3), StatutReservation.ANNULEE);

            // Une location terminée + facture en juillet 2029 (CA)
            Reservation passee = reservation(c, clio, LocalDate.of(2029, 7, 1), LocalDate.of(2029, 7, 4), StatutReservation.CONVERTIE);
            Location l = new Location();
            l.setReservation(passee);
            l.setAgent(a);
            l.setDateDepart(passee.getDateDebut());
            l.setDateRetourPrevue(passee.getDateFin());
            l.setDateRetourReelle(passee.getDateFin().plusDays(1));
            l.setKmDepart(1000);
            l.setKmRetour(1500);
            l.setCarburantDepart(100);
            l.setCarburantRetour(60);
            l.setStatut(StatutLocation.TERMINEE);
            locationDao.save(l);
            Facture f = new Facture();
            f.setLocation(l);
            f.setNumero("F-2029-000001");
            f.setDateEmission(l.getDateRetourReelle());
            f.setNbJours(3);
            f.setJoursRetard(1);
            f.setMontantLocation(new BigDecimal("900.00"));
            f.setMontantOptions(BigDecimal.ZERO);
            f.setPenalites(new BigDecimal("450.00"));
            f.setMontantHT(new BigDecimal("1350.00"));
            f.setTauxTva(new BigDecimal("0.2000"));
            f.setMontantTva(new BigDecimal("270.00"));
            f.setMontantTTC(new BigDecimal("1620.00"));
            factureDao.save(f);

            Maintenance m = new Maintenance();
            m.setVehicule(clio);
            m.setDateDebut(LocalDate.of(2029, 8, 1));
            m.setType("Vidange");
            m.setKilometrage(1500);
            maintenanceDao.save(m);

            clientId = c.getId();
            agentId = a.getId();
            suvId = duster.getId();
            citadineId = clio.getId();
            gpsId = gps.getId();
            siegeId = siege.getId();
        });
    }

    @AfterAll
    static void fermer() {
        HibernateUtil.fermer();
    }

    @Test
    void heritageJoinedRetrouveLeBonSousType() {
        Tx.run(() -> {
            Utilisateur u = utilisateurDao.findByEmail("SARA@test.ma");
            assertTrue(u instanceof Client);
            assertEquals(LocalDate.of(1995, 5, 5), ((Client) u).getDateNaissance());
            assertTrue(utilisateurDao.findById(agentId) instanceof Agent);
            assertNull(utilisateurDao.findByEmail("inconnu@test.ma"));
        });
    }

    @Test
    void manyToManyReservationEquipements() {
        Tx.run(() -> {
            List<Reservation> rs = reservationDao.findByClient(clientId);
            Reservation duster = rs.stream().filter(r -> r.getVehicule().getId().equals(suvId)).findFirst().orElseThrow();
            assertEquals(2, duster.getEquipements().size());
            assertEquals(2, equipementDao.findByIds(Set.of(gpsId, siegeId)).size());
        });
    }

    @Test
    void oneToManyCategorieVehiculesEtVehiculeMaintenances() {
        Tx.run(() -> {
            Categorie suv = vehiculeDao.findById(suvId).getCategorie();
            assertEquals(1, suv.getVehicules().size());
            assertEquals(1, vehiculeDao.findById(citadineId).getMaintenances().size());
            assertNotNull(maintenanceDao.findEnCours(citadineId));
            assertNull(maintenanceDao.findEnCours(suvId));
        });
    }

    @Test
    void countConflitsDetecteLeChevauchement() {
        Tx.run(() -> {
            assertEquals(1, reservationDao.countConflits(suvId, J.plusDays(2), J.plusDays(5)));  // chevauche la fin
            assertEquals(1, reservationDao.countConflits(suvId, J.minusDays(3), J));             // touche le début
            assertEquals(1, reservationDao.countConflits(suvId, J.plusDays(1), J.plusDays(2)));  // incluse
            assertEquals(0, reservationDao.countConflits(suvId, J.plusDays(4), J.plusDays(6)));  // juste après
            assertEquals(0, reservationDao.countConflits(citadineId, J, J.plusDays(3)));         // ANNULEE ignorée
        });
    }

    @Test
    void findDisponiblesEtRechercheMulticritere() {
        Tx.run(() -> {
            List<Vehicule> libres = vehiculeDao.findDisponibles(J, J.plusDays(1));
            assertEquals(1, libres.size());
            assertEquals(citadineId, libres.get(0).getId());

            CritereRecherche c = new CritereRecherche();
            c.setMotCle("dus");
            assertEquals(1, vehiculeDao.rechercher(c).size());
            c.setDateDebut(J);
            c.setDateFin(J.plusDays(1));
            assertEquals(0, vehiculeDao.rechercher(c).size()); // Duster pris sur la période

            CritereRecherche prix = new CritereRecherche();
            prix.setPrixMax(new BigDecimal("350"));
            prix.setCarburant(Carburant.DIESEL);
            assertEquals(1, vehiculeDao.rechercher(prix).size());
            // une valeur hostile reste une simple valeur (setParameter)
            CritereRecherche injection = new CritereRecherche();
            injection.setMotCle("' or 1=1 --");
            assertEquals(0, vehiculeDao.rechercher(injection).size());
        });
    }

    @Test
    void chiffreDAffairesParMoisEtParCategorie() {
        Tx.run(() -> {
            assertEquals(new BigDecimal("1350.00"), factureDao.caParMois(2029).get(7));
            assertEquals(new BigDecimal("1350.00"), factureDao.caParCategorie(2029).get("Citadine"));
            assertEquals(List.of(2029), factureDao.anneesFacturees());
            assertEquals(1, factureDao.findByClient(clientId).size());
            assertEquals(1, locationDao.findTerminees().size());
            assertEquals(1, locationDao.findByAgent(agentId).size());
            assertEquals(0, locationDao.findEnCours().size());
        });
    }

    @Test
    void emailUniqueGarantiParLaBase() {
        assertThrows(DaoException.class, () -> Tx.run(() -> {
            Client doublon = new Client();
            doublon.setNom("X");
            doublon.setPrenom("Y");
            doublon.setEmail("sara@test.ma");
            doublon.setMotDePasseHash("h");
            doublon.setCreeLe(LocalDateTime.now());
            utilisateurDao.save(doublon);
        }));
    }

    // --------------------------------------------------------------- aides

    private static Categorie categorie(String libelle) {
        Categorie c = new Categorie();
        c.setLibelle(libelle);
        return categorieDao.save(c);
    }

    private static Vehicule vehicule(String marque, String modele, String immat, String tarif, Categorie cat) {
        Vehicule v = new Vehicule();
        v.setMarque(marque);
        v.setModele(modele);
        v.setImmatriculation(immat);
        v.setCarburant(Carburant.DIESEL);
        v.setBoite(BoiteVitesse.MANUELLE);
        v.setNbPlaces(5);
        v.setTarifJournalier(new BigDecimal(tarif));
        v.setKilometrage(1000);
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setCategorie(cat);
        cat.getVehicules().add(v);
        return vehiculeDao.save(v);
    }

    private static Equipement equipement(String libelle, String prix) {
        Equipement e = new Equipement();
        e.setLibelle(libelle);
        e.setPrixJournalier(new BigDecimal(prix));
        return equipementDao.save(e);
    }

    private static Reservation reservation(Client c, Vehicule v, LocalDate debut, LocalDate fin, StatutReservation statut) {
        Reservation r = new Reservation();
        r.setClient(c);
        r.setVehicule(v);
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setDateCreation(LocalDateTime.now());
        r.setStatut(statut);
        return reservationDao.save(r);
    }
}
