package ma.uir.awd.metier.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.BoiteVitesse;
import ma.uir.awd.model.Carburant;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

/** Petits constructeurs d'objets pour les tests. */
final class Donnees {

    private Donnees() {
    }

    static Categorie categorie(String libelle) {
        Categorie c = new Categorie();
        c.setLibelle(libelle);
        return c;
    }

    static Vehicule vehicule(String tarif, Categorie categorie) {
        Vehicule v = new Vehicule();
        v.setMarque("Dacia");
        v.setModele("Duster");
        v.setImmatriculation("12345-A-1");
        v.setCarburant(Carburant.DIESEL);
        v.setBoite(BoiteVitesse.MANUELLE);
        v.setNbPlaces(5);
        v.setTarifJournalier(new BigDecimal(tarif));
        v.setKilometrage(10_000);
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setCategorie(categorie);
        return v;
    }

    static Equipement equipement(String libelle, String prix) {
        Equipement e = new Equipement();
        e.setLibelle(libelle);
        e.setPrixJournalier(new BigDecimal(prix));
        return e;
    }

    static Client client(String email) {
        Client c = new Client();
        c.setNom("Alaoui");
        c.setPrenom("Sara");
        c.setEmail(email);
        c.setNumeroPermis("12/345678");
        c.setDateNaissance(LocalDate.now().minusYears(30));
        c.setMotDePasseHash("x");
        c.setCreeLe(LocalDateTime.now());
        return c;
    }

    static Agent agent() {
        Agent a = new Agent();
        a.setNom("Benali");
        a.setPrenom("Yassine");
        a.setEmail("agent@test.ma");
        a.setMatricule("AG-900");
        a.setMotDePasseHash("x");
        a.setCreeLe(LocalDateTime.now());
        return a;
    }
}
