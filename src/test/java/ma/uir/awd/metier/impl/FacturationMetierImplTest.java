package ma.uir.awd.metier.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.Vehicule;
import org.junit.jupiter.api.Test;

class FacturationMetierImplTest {

    private static final LocalDate DEPART = LocalDate.of(2026, 7, 10);

    private static Location location(String tarif, int joursPrevus, int joursRetard, Equipement... options) {
        Vehicule v = Donnees.vehicule(tarif, Donnees.categorie("SUV"));
        Reservation r = new Reservation();
        r.setVehicule(v);
        r.setDateDebut(DEPART);
        r.setDateFin(DEPART.plusDays(joursPrevus));
        r.setEquipements(new LinkedHashSet<>(List.of(options)));
        Location l = new Location();
        l.setId(123L);
        l.setReservation(r);
        l.setDateDepart(DEPART);
        l.setDateRetourPrevue(DEPART.plusDays(joursPrevus));
        l.setDateRetourReelle(DEPART.plusDays(joursPrevus + joursRetard));
        return l;
    }

    /** L'exemple de la slide 17 : 3 j × 400 + GPS 3 × 30 + 1 j de retard × 400 × 1,5 → TTC 2 268 MAD. */
    @Test
    void exempleDeLaSlide17() {
        Location l = location("400", 3, 1, Donnees.equipement("GPS", "30"));

        Facture f = FacturationMetierImpl.calculer(l, new BigDecimal("0.20"), new BigDecimal("1.5"));

        assertEquals(3, f.getNbJours());
        assertEquals(1, f.getJoursRetard());
        assertEquals(new BigDecimal("1200.00"), f.getMontantLocation());
        assertEquals(new BigDecimal("90.00"), f.getMontantOptions());
        assertEquals(new BigDecimal("600.00"), f.getPenalites());
        assertEquals(new BigDecimal("1890.00"), f.getMontantHT());
        assertEquals(new BigDecimal("378.00"), f.getMontantTva());
        assertEquals(new BigDecimal("2268.00"), f.getMontantTTC());
        assertEquals("F-2026-000123", f.getNumero());
        assertEquals(l.getDateRetourReelle(), f.getDateEmission());
    }

    @Test
    void auMoinsUnJourFactureEtPasDeRetardNegatif() {
        // départ et retour prévu le même jour, retour réel anticipé impossible à facturer en négatif
        Location l = location("250", 0, 0);

        Facture f = FacturationMetierImpl.calculer(l, new BigDecimal("0.20"), new BigDecimal("1.5"));

        assertEquals(1, f.getNbJours());
        assertEquals(0, f.getJoursRetard());
        assertEquals(new BigDecimal("250.00"), f.getMontantHT());
        assertEquals(new BigDecimal("300.00"), f.getMontantTTC());
    }

    @Test
    void retourAnticipeNeGenerePasDePenalite() {
        Location l = location("300", 5, 0);
        l.setDateRetourReelle(DEPART.plusDays(3));

        Facture f = FacturationMetierImpl.calculer(l, new BigDecimal("0.20"), new BigDecimal("1.5"));

        assertEquals(0, f.getJoursRetard());
        assertEquals(new BigDecimal("0.00"), f.getPenalites());
        assertEquals(new BigDecimal("1500.00"), f.getMontantLocation());
    }

    @Test
    void laFactureFigeLeTauxDeTvaDuJour() {
        Fakes.ParametresDao parametres = new Fakes.ParametresDao();
        parametres.save(new Parametres(new BigDecimal("0.10"), new BigDecimal("2")));
        FacturationMetierImpl metier = new FacturationMetierImpl(parametres, new Fakes.FactureDao());

        Facture f = metier.calculer(location("100", 2, 1));

        assertEquals(new BigDecimal("0.1000"), f.getTauxTva());
        assertEquals(new BigDecimal("400.00"), f.getMontantHT()); // 200 + 1 × 100 × 2
        assertEquals(new BigDecimal("440.00"), f.getMontantTTC());
    }

    @Test
    void impossibleDeFacturerAvantLeRetour() {
        Location l = location("100", 2, 0);
        l.setDateRetourReelle(null);
        assertThrows(MetierException.class,
                () -> FacturationMetierImpl.calculer(l, new BigDecimal("0.20"), BigDecimal.ONE));
    }
}
