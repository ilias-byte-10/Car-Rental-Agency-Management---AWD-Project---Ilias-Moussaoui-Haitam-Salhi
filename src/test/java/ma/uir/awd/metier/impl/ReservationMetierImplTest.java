package ma.uir.awd.metier.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.uir.awd.metier.ConflitReservationException;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.metier.VehiculeIndisponibleException;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationMetierImplTest {

    private final Fakes.ReservationDao reservations = new Fakes.ReservationDao();
    private final Fakes.VehiculeDao vehicules = new Fakes.VehiculeDao();
    private final Fakes.EquipementDao equipements = new Fakes.EquipementDao();
    private final Fakes.UtilisateurDao utilisateurs = new Fakes.UtilisateurDao();
    private ReservationMetierImpl metier;
    private Client client;
    private Vehicule vehicule;
    private Equipement gps;
    private final LocalDate lundi = LocalDate.now().plusDays(10);

    @BeforeEach
    void preparer() {
        metier = new ReservationMetierImpl(reservations, vehicules, equipements, utilisateurs);
        client = (Client) utilisateurs.save(Donnees.client("sara@test.ma"));
        vehicule = vehicules.save(Donnees.vehicule("400", Donnees.categorie("SUV")));
        gps = equipements.save(Donnees.equipement("GPS", "30"));
    }

    @Test
    void reserverSansConflitEnregistreUneReservationConfirmee() {
        Reservation r = metier.reserver(client.getId(), vehicule.getId(), lundi, lundi.plusDays(3), List.of(gps.getId()));

        assertNotNull(r.getId());
        assertEquals(StatutReservation.CONFIRMEE, r.getStatut());
        assertEquals(1, r.getEquipements().size());
        assertEquals(3, r.nbJours());
        assertNotNull(r.getDateCreation());
    }

    @Test
    void periodeQuiChevaucheEstRefusee() {
        metier.reserver(client.getId(), vehicule.getId(), lundi, lundi.plusDays(3), List.of());

        assertThrows(ConflitReservationException.class,
                () -> metier.reserver(client.getId(), vehicule.getId(), lundi.plusDays(3), lundi.plusDays(5), List.of()));
        assertThrows(ConflitReservationException.class,
                () -> metier.reserver(client.getId(), vehicule.getId(), lundi.minusDays(2), lundi, List.of()));
        assertFalse(metier.estDisponible(vehicule.getId(), lundi.plusDays(1), lundi.plusDays(2)));
    }

    @Test
    void periodeAdjacenteEstAcceptee() {
        metier.reserver(client.getId(), vehicule.getId(), lundi, lundi.plusDays(3), List.of());

        assertTrue(metier.estDisponible(vehicule.getId(), lundi.plusDays(4), lundi.plusDays(6)));
        assertNotNull(metier.reserver(client.getId(), vehicule.getId(), lundi.plusDays(4), lundi.plusDays(6), List.of()));
    }

    @Test
    void vehiculeEnMaintenanceNonReservable() {
        vehicule.setStatut(StatutVehicule.EN_MAINTENANCE);

        assertThrows(VehiculeIndisponibleException.class,
                () -> metier.reserver(client.getId(), vehicule.getId(), lundi, lundi.plusDays(1), List.of()));
        assertFalse(metier.estDisponible(vehicule.getId(), lundi, lundi.plusDays(1)));
    }

    @Test
    void datesInvalidesRefusees() {
        LocalDate hier = LocalDate.now().minusDays(1);
        assertThrows(ValidationException.class,
                () -> metier.reserver(client.getId(), vehicule.getId(), hier, lundi, List.of()));
        assertThrows(ValidationException.class,
                () -> metier.reserver(client.getId(), vehicule.getId(), lundi, lundi.minusDays(1), List.of()));
    }

    @Test
    void annulationLibereLeVehicule() {
        Reservation r = metier.reserver(client.getId(), vehicule.getId(), lundi, lundi.plusDays(3), List.of());

        metier.annuler(r.getId(), client.getId());

        assertEquals(StatutReservation.ANNULEE, r.getStatut());
        assertTrue(metier.estDisponible(vehicule.getId(), lundi, lundi.plusDays(3)));
    }

    @Test
    void unClientNePeutPasAnnulerLaReservationDUnAutre() {
        Reservation r = metier.reserver(client.getId(), vehicule.getId(), lundi, lundi.plusDays(3), List.of());
        Client autre = (Client) utilisateurs.save(Donnees.client("autre@test.ma"));

        assertThrows(MetierException.class, () -> metier.annuler(r.getId(), autre.getId()));
        assertEquals(StatutReservation.CONFIRMEE, r.getStatut());
    }
}
