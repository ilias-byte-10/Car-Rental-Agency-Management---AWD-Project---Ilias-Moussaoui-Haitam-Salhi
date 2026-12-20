package ma.uir.awd.metier.ml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.seed.GenerateurDonnees;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pipeline ML complet sur les données du générateur (sans base de données). */
class RisqueRetardTest {

    private static List<Location> terminees;
    private static List<String> categories;
    private static EntraineurRisque.Resultat resultat;

    @BeforeAll
    static void entrainer() {
        GenerateurDonnees g = new GenerateurDonnees(LocalDate.of(2026, 12, 20), 42L);
        g.generer();
        terminees = g.getLocations().stream()
                .filter(l -> l.getStatut() == StatutLocation.TERMINEE)
                .sorted(Comparator.comparing(Location::getDateDepart).thenComparing(Location::getId))
                .collect(Collectors.toList());
        categories = terminees.stream().map(l -> l.getReservation().getVehicule().getCategorie().getLibelle())
                .distinct().sorted().collect(Collectors.toList());
        resultat = EntraineurRisque.entrainer(JeuDeDonnees.construire(terminees, categories), categories, 100);
    }

    @Test
    void auMoinsMilleLocationsSurDeuxAns() {
        assertTrue(terminees.size() >= 1000, "locations terminées : " + terminees.size());
        LocalDate premier = terminees.get(0).getDateDepart();
        LocalDate dernier = terminees.get(terminees.size() - 1).getDateDepart();
        assertTrue(premier.plusMonths(23).isBefore(dernier));
    }

    @Test
    void splitTemporel8020() {
        assertEquals(terminees.size(), resultat.getNbTrain() + resultat.getNbTest());
        assertEquals(Math.round(terminees.size() * 0.8), resultat.getNbTrain());
    }

    @Test
    void leModeleBatLesDeuxBaselines() {
        ModeleRisque m = resultat.getModele();
        assertTrue(m.getF1() > m.getF1Majoritaire(), "F1 modèle " + m.getF1() + " vs majoritaire " + m.getF1Majoritaire());
        assertTrue(m.getF1() > m.getF1Regle(), "F1 modèle " + m.getF1() + " vs règle " + m.getF1Regle());
    }

    @Test
    void sauvegardeEtRechargementDonnentLaMemePrediction(@TempDir Path dossier) throws Exception {
        ModeleRisque m = resultat.getModele();
        Path fichier = dossier.resolve("modele.ser");
        m.enregistrer(fichier);
        ModeleRisque recharge = ModeleRisque.charger(fichier);

        double[] x = JeuDeDonnees.construire(terminees, categories).getX()[terminees.size() - 1];
        assertEquals(m.probabiliteRetard(x), recharge.probabiliteRetard(x), 1e-12);
        assertEquals(m.getSeuil(), recharge.getSeuil());
    }

    @Test
    void aucuneFuiteLHistoriqueNeCompteQueLesRetoursAvantLeDepart() {
        Client client = new Client();
        client.setId(1L);
        client.setDateNaissance(LocalDate.of(1990, 1, 1));
        Categorie cat = new Categorie();
        cat.setLibelle("SUV");
        Vehicule v = new Vehicule();
        v.setCategorie(cat);
        v.setTarifJournalier(BigDecimal.TEN);

        LocalDate depart = LocalDate.of(2026, 6, 15);
        List<Location> historique = new ArrayList<>();
        historique.add(terminee(client, v, depart.minusDays(20), depart.minusDays(10), depart.minusDays(8)));  // avant, en retard
        historique.add(terminee(client, v, depart.minusDays(5), depart.plusDays(1), depart.plusDays(3)));     // rendue APRÈS le départ

        Reservation r = new Reservation();
        r.setClient(client);
        r.setVehicule(v);
        r.setDateDebut(depart);
        r.setDateFin(depart.plusDays(4));
        r.setDateCreation(LocalDateTime.of(2026, 6, 1, 10, 0));

        double[] x = ExtracteurFeatures.extraire(r, depart, historique, List.of("Citadine", "SUV"));

        assertEquals(4, x[0]);   // dureePrevue
        assertEquals(6, x[1]);   // moisDepart
        assertEquals(1, x[2]);   // lundi
        assertEquals(0, x[3]);   // pas le week-end
        assertEquals(36, x[4]);  // ageClient
        assertEquals(1, x[5]);   // seule la location rendue avant le départ compte
        assertEquals(1.0, x[6]); // et elle était en retard
        assertEquals(14, x[8]);  // réservée 14 jours à l'avance
        assertEquals(0, x[9]);   // one-hot Citadine
        assertEquals(1, x[10]);  // one-hot SUV
    }

    private static Location terminee(Client c, Vehicule v, LocalDate depart, LocalDate prevue, LocalDate reelle) {
        Reservation r = new Reservation();
        r.setClient(c);
        r.setVehicule(v);
        Location l = new Location();
        l.setReservation(r);
        l.setDateDepart(depart);
        l.setDateRetourPrevue(prevue);
        l.setDateRetourReelle(reelle);
        l.setStatut(StatutLocation.TERMINEE);
        return l;
    }
}
