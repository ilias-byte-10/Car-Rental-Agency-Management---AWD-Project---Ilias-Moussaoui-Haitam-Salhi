package ma.uir.awd.metier.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.metier.VehiculeIndisponibleException;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocationMetierImplTest {

    private final Fakes.LocationDao locations = new Fakes.LocationDao();
    private final Fakes.ReservationDao reservations = new Fakes.ReservationDao();
    private final Fakes.VehiculeDao vehicules = new Fakes.VehiculeDao();
    private final Fakes.UtilisateurDao utilisateurs = new Fakes.UtilisateurDao();
    private final Fakes.FactureDao factures = new Fakes.FactureDao();
    private LocationMetierImpl metier;
    private Vehicule vehicule;
    private Agent agent;
    private Reservation reservation;

    @BeforeEach
    void preparer() {
        Fakes.ParametresDao parametres = new Fakes.ParametresDao();
        parametres.save(new Parametres(new BigDecimal("0.20"), new BigDecimal("1.5")));
        metier = new LocationMetierImpl(locations, reservations, vehicules, utilisateurs, factures,
                new FacturationMetierImpl(parametres, factures));
        vehicule = vehicules.save(Donnees.vehicule("400", Donnees.categorie("SUV")));
        agent = (Agent) utilisateurs.save(Donnees.agent());
        Client client = (Client) utilisateurs.save(Donnees.client("sara@test.ma"));
        reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(LocalDate.now());
        reservation.setDateFin(LocalDate.now().plusDays(3));
        reservation.setDateCreation(LocalDateTime.now().minusDays(5));
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservations.save(reservation);
    }

    @Test
    void pickUpMetAJourLesStatutsAutomatiquement() {
        Location l = metier.demarrer(reservation.getId(), agent.getId(), 10_050, 100);

        assertNotNull(l.getId());
        assertEquals(StatutLocation.EN_COURS, l.getStatut());
        assertEquals(StatutReservation.CONVERTIE, reservation.getStatut());
        assertEquals(StatutVehicule.LOUE, vehicule.getStatut());
        assertEquals(reservation.getDateFin(), l.getDateRetourPrevue());
        assertSame(agent, l.getAgent());
    }

    @Test
    void pickUpRefuseSiLeVehiculeEstEncoreLoue() {
        vehicule.setStatut(StatutVehicule.LOUE);
        assertThrows(VehiculeIndisponibleException.class,
                () -> metier.demarrer(reservation.getId(), agent.getId(), 10_050, 100));
    }

    @Test
    void pickUpRefuseUnCompteurQuiRecule() {
        assertThrows(ValidationException.class, () -> metier.demarrer(reservation.getId(), agent.getId(), 9_000, 100));
    }

    @Test
    void uneReservationNeSeConvertitQuUneFois() {
        metier.demarrer(reservation.getId(), agent.getId(), 10_050, 100);
        assertThrows(MetierException.class, () -> metier.demarrer(reservation.getId(), agent.getId(), 10_050, 100));
    }

    @Test
    void retourRefuseUnKilometrageInferieurAuDepart() {
        Location l = metier.demarrer(reservation.getId(), agent.getId(), 10_050, 100);

        ValidationException e = assertThrows(ValidationException.class,
                () -> metier.enregistrerRetour(l.getId(), LocalDate.now(), 10_000, 50));
        assertEquals("kmRetour", e.getChamp());
        assertEquals(StatutLocation.EN_COURS, l.getStatut());
    }

    @Test
    void retourEnRetardTermineLaLocationEtGenereLaFacture() {
        // location démarrée il y a 5 jours, retour prévu il y a 2 jours
        Location l = metier.demarrer(reservation.getId(), agent.getId(), 10_050, 100);
        l.setDateDepart(LocalDate.now().minusDays(5));
        l.setDateRetourPrevue(LocalDate.now().minusDays(2));
        assertTrue(l.isEnRetard());
        assertEquals(2, l.getJoursRetard());

        Facture f = metier.enregistrerRetour(l.getId(), LocalDate.now(), 10_900, 40);

        assertEquals(StatutLocation.TERMINEE, l.getStatut());
        assertEquals(StatutVehicule.DISPONIBLE, vehicule.getStatut());
        assertEquals(10_900, vehicule.getKilometrage());
        assertEquals(2, f.getJoursRetard());
        assertEquals(new BigDecimal("1200.00"), f.getMontantLocation());    // 3 j × 400
        assertEquals(new BigDecimal("1200.00"), f.getPenalites());          // 2 × 400 × 1,5
        assertEquals(new BigDecimal("2880.00"), f.getMontantTTC());         // 2 400 × 1,2
        assertSame(f, factures.findById(f.getId()));
        assertSame(f, l.getFacture());
    }
}
