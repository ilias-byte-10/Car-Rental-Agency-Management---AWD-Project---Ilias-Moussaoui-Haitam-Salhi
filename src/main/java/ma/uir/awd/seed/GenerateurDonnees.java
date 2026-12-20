package ma.uir.awd.seed;

import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeMap;
import java.util.stream.Collectors;
import ma.uir.awd.metier.impl.FacturationMetierImpl;
import ma.uir.awd.model.Administrateur;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.BoiteVitesse;
import ma.uir.awd.model.Carburant;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Client;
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
import org.mindrot.jbcrypt.BCrypt;

/**
 * Générateur Java → sql/seed.sql : deux ans d'activité (cible ≈ 1 500 locations) avec des motifs
 * voulus, que le modèle ML doit retrouver :
 * <ul>
 *   <li>pics de demande l'été et le week-end, SUV plus demandés l'été ;</li>
 *   <li>≈ 15 % de clients « à risque », beaucoup plus souvent en retard ;</li>
 *   <li>plus de retards sur les longues durées, chez les jeunes conducteurs et les réservations de dernière minute.</li>
 * </ul>
 * Les factures sont calculées avec FacturationMetierImpl : elles sont identiques à celles de l'application.
 *
 * <p>Lancement (depuis la racine du projet) :
 * {@code mvn -q compile exec:java} n'est pas nécessaire : clic droit › Run 'GenerateurDonnees.main()' dans IntelliJ,
 * ou {@code java -cp target/classes;<classpath> ma.uir.awd.seed.GenerateurDonnees [sortie] [date-de-reference]}.</p>
 */
public final class GenerateurDonnees {

    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final BigDecimal TVA = new BigDecimal("0.2000");
    private static final BigDecimal TAUX_RETARD = new BigDecimal("1.50");
    private static final int REVISION_TOUS_LES_KM = 15_000;
    private static final int NB_CLIENTS = 320;

    private static final String[] PRENOMS = {
        "Amine", "Youssef", "Mehdi", "Omar", "Hamza", "Ayoub", "Anas", "Karim", "Rachid", "Hicham",
        "Soufiane", "Ilyas", "Adam", "Reda", "Nabil", "Said", "Khalid", "Mohamed", "Ahmed", "Zakaria",
        "Sara", "Salma", "Imane", "Fatima Zahra", "Khadija", "Meryem", "Nadia", "Hajar", "Ghita", "Yasmine",
        "Houda", "Asmae", "Kawtar", "Leila", "Samira", "Hiba", "Chaimae", "Oumaima", "Nora", "Siham"
    };
    private static final String[] NOMS = {
        "Alaoui", "Benali", "El Fassi", "Idrissi", "Tazi", "Bennani", "Chraibi", "Berrada", "Lahlou", "Benjelloun",
        "Amrani", "Ouazzani", "Kettani", "Sqalli", "Bouzidi", "El Amrani", "Naciri", "Mansouri", "Ziani", "Haddad",
        "Cherkaoui", "Belkadi", "Rami", "Saidi", "Lamrani", "Filali", "Hajji", "Tahiri", "Skalli", "Zerouali"
    };
    private static final String[] VILLES = {"Rabat", "Salé", "Témara", "Kénitra", "Casablanca", "Skhirat"};
    private static final String[] RUES = {"Avenue Mohammed V", "Rue Oued Fès", "Avenue Hassan II", "Rue Patrice Lumumba",
        "Boulevard Al Massira", "Rue Ibn Sina", "Avenue Allal Ben Abdellah", "Rue de Tunis"};
    private static final String[] TYPES_REVISION = {"Révision", "Vidange", "Pneumatiques", "Freinage"};

    /** Catégorie, marque, modèle, carburant, boîte, places, tarif journalier (MAD), nombre d'exemplaires. */
    private record ModeleFlotte(String categorie, String marque, String modele, Carburant carburant,
                                BoiteVitesse boite, int places, int tarif, int exemplaires) {
    }

    private static final List<ModeleFlotte> FLOTTE = List.of(
        new ModeleFlotte("Citadine", "Dacia", "Sandero", Carburant.ESSENCE, BoiteVitesse.MANUELLE, 5, 250, 3),
        new ModeleFlotte("Citadine", "Renault", "Clio 5", Carburant.ESSENCE, BoiteVitesse.MANUELLE, 5, 300, 2),
        new ModeleFlotte("Citadine", "Peugeot", "208", Carburant.DIESEL, BoiteVitesse.MANUELLE, 5, 300, 2),
        new ModeleFlotte("Citadine", "Hyundai", "i10", Carburant.ESSENCE, BoiteVitesse.MANUELLE, 4, 250, 2),
        new ModeleFlotte("Citadine", "Kia", "Picanto", Carburant.ESSENCE, BoiteVitesse.AUTOMATIQUE, 4, 270, 1),
        new ModeleFlotte("Citadine", "Fiat", "500", Carburant.ESSENCE, BoiteVitesse.MANUELLE, 4, 280, 1),
        new ModeleFlotte("Citadine", "Toyota", "Yaris Hybride", Carburant.HYBRIDE, BoiteVitesse.AUTOMATIQUE, 5, 320, 1),
        new ModeleFlotte("Compacte", "Volkswagen", "Golf 8", Carburant.DIESEL, BoiteVitesse.MANUELLE, 5, 400, 2),
        new ModeleFlotte("Compacte", "Peugeot", "308", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 420, 2),
        new ModeleFlotte("Compacte", "Renault", "Mégane", Carburant.DIESEL, BoiteVitesse.MANUELLE, 5, 380, 1),
        new ModeleFlotte("Compacte", "Seat", "Leon", Carburant.ESSENCE, BoiteVitesse.MANUELLE, 5, 380, 1),
        new ModeleFlotte("Compacte", "Toyota", "Corolla Hybride", Carburant.HYBRIDE, BoiteVitesse.AUTOMATIQUE, 5, 450, 1),
        new ModeleFlotte("Berline", "Skoda", "Octavia", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 500, 2),
        new ModeleFlotte("Berline", "Peugeot", "508", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 600, 1),
        new ModeleFlotte("Berline", "Volkswagen", "Passat", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 600, 1),
        new ModeleFlotte("Berline", "Mercedes-Benz", "Classe C", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 900, 1),
        new ModeleFlotte("Berline", "BMW", "Série 3", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 950, 1),
        new ModeleFlotte("Berline", "Tesla", "Model 3", Carburant.ELECTRIQUE, BoiteVitesse.AUTOMATIQUE, 5, 1000, 1),
        new ModeleFlotte("SUV", "Dacia", "Duster", Carburant.DIESEL, BoiteVitesse.MANUELLE, 5, 400, 3),
        new ModeleFlotte("SUV", "Hyundai", "Tucson", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 650, 2),
        new ModeleFlotte("SUV", "Peugeot", "3008", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 650, 1),
        new ModeleFlotte("SUV", "Toyota", "RAV4 Hybride", Carburant.HYBRIDE, BoiteVitesse.AUTOMATIQUE, 5, 750, 1),
        new ModeleFlotte("SUV", "Kia", "Sportage", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, 650, 1),
        new ModeleFlotte("SUV", "Toyota", "Land Cruiser", Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 7, 1400, 1),
        new ModeleFlotte("Utilitaire", "Renault", "Kangoo", Carburant.DIESEL, BoiteVitesse.MANUELLE, 5, 350, 1),
        new ModeleFlotte("Utilitaire", "Peugeot", "Partner", Carburant.DIESEL, BoiteVitesse.MANUELLE, 3, 350, 1),
        new ModeleFlotte("Utilitaire", "Renault", "Trafic", Carburant.DIESEL, BoiteVitesse.MANUELLE, 9, 700, 1),
        new ModeleFlotte("Utilitaire", "Fiat", "Ducato", Carburant.DIESEL, BoiteVitesse.MANUELLE, 3, 650, 1)
    );

    private static final Map<String, String> DESCRIPTIONS = Map.of(
        "Citadine", "Petite voiture économique, idéale en ville.",
        "Compacte", "Polyvalente, confortable sur route comme en ville.",
        "Berline", "Grand confort et coffre spacieux pour les longs trajets.",
        "SUV", "Position de conduite haute, parfait pour les vacances en famille.",
        "Utilitaire", "Transport de marchandises et déménagements."
    );

    private final Random rnd;
    private final LocalDate ref;
    private final LocalDate debut;

    private final List<Categorie> categories = new ArrayList<>();
    private final List<Vehicule> vehicules = new ArrayList<>();
    private final List<Equipement> equipements = new ArrayList<>();
    private final List<Utilisateur> utilisateurs = new ArrayList<>();
    private final List<Agent> agents = new ArrayList<>();
    private final List<Client> clients = new ArrayList<>();
    private final Set<Long> clientsARisque = new HashSet<>();
    private final List<Maintenance> maintenances = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private final List<Location> locations = new ArrayList<>();
    private final List<Facture> factures = new ArrayList<>();

    private final Map<Long, LocalDate> libreA = new HashMap<>();
    private final Map<Long, Integer> kmDepuisRevision = new HashMap<>();
    private final Set<Long> reservesPourMaintenance = new HashSet<>();

    public GenerateurDonnees(LocalDate dateReference, long graine) {
        this.rnd = new Random(graine);
        this.ref = dateReference;
        this.debut = dateReference.minusYears(2);
    }

    public static void main(String[] args) throws IOException {
        Path sortie = Paths.get(args.length > 0 ? args[0] : "sql/seed.sql");
        LocalDate ref = args.length > 1 ? LocalDate.parse(args[1]) : LocalDate.now();
        GenerateurDonnees g = new GenerateurDonnees(ref, 42L);
        g.generer();
        g.ecrire(sortie);
        g.afficherResume(sortie);
    }

    public void generer() {
        creerReferentiel();
        creerUtilisateurs();
        creerFlotte();
        for (LocalDate d = debut; !d.isAfter(ref.plusDays(30)); d = d.plusDays(1)) {
            int demandes = poisson(demandeMoyenne(d));
            for (int k = 0; k < demandes; k++) {
                creerDemande(d);
            }
        }
        cloturerEtat();
    }

    // ------------------------------------------------------------------ référentiel

    private void creerReferentiel() {
        long id = 1;
        for (String libelle : List.of("Citadine", "Compacte", "Berline", "SUV", "Utilitaire")) {
            Categorie c = new Categorie();
            c.setId(id++);
            c.setLibelle(libelle);
            c.setDescription(DESCRIPTIONS.get(libelle));
            categories.add(c);
        }
        Object[][] options = {
            {"GPS", "30.00"}, {"Siège enfant", "25.00"}, {"Conducteur supplémentaire", "50.00"},
            {"Wi-Fi portable", "20.00"}, {"Porte-vélos", "35.00"}
        };
        id = 1;
        for (Object[] o : options) {
            Equipement e = new Equipement();
            e.setId(id++);
            e.setLibelle((String) o[0]);
            e.setPrixJournalier(new BigDecimal((String) o[1]));
            equipements.add(e);
        }
    }

    private void creerUtilisateurs() {
        String hashAdmin = BCrypt.hashpw("admin123", BCrypt.gensalt(10));
        String hashAgent = BCrypt.hashpw("agent123", BCrypt.gensalt(10));
        String hashClient = BCrypt.hashpw("client123", BCrypt.gensalt(10));
        long id = 1;
        LocalDateTime ouverture = debut.minusMonths(1).atTime(9, 0);

        Administrateur admin = new Administrateur();
        remplir(admin, id++, "Agence", "Admin", "admin@agence.ma", hashAdmin, ouverture);
        utilisateurs.add(admin);

        String[][] equipe = {{"Benali", "Yassine"}, {"Idrissi", "Salma"}, {"Tazi", "Omar"}};
        for (int i = 0; i < equipe.length; i++) {
            Agent a = new Agent();
            remplir(a, id++, equipe[i][0], equipe[i][1], "agent" + (i + 1) + "@agence.ma", hashAgent, ouverture);
            a.setMatricule(String.format("AG-%03d", i + 1));
            utilisateurs.add(a);
            agents.add(a);
        }

        Set<String> emails = new HashSet<>();
        for (int i = 0; i < NB_CLIENTS; i++) {
            Client c = new Client();
            String prenom = i == 0 ? "Amine" : PRENOMS[rnd.nextInt(PRENOMS.length)];
            String nom = i == 0 ? "El Fassi" : NOMS[rnd.nextInt(NOMS.length)];
            String email = i == 0 ? "client@mail.ma" : slug(prenom) + "." + slug(nom) + (i + 1) + "@mail.ma";
            emails.add(email);
            LocalDateTime inscription = debut.minusDays(30).plusDays(rnd.nextInt(600)).atTime(10 + rnd.nextInt(10), rnd.nextInt(60));
            remplir(c, id++, nom, prenom, email, hashClient, inscription);
            boolean jeune = rnd.nextDouble() < 0.18;
            int age = jeune ? 19 + rnd.nextInt(6) : 25 + rnd.nextInt(46);
            c.setDateNaissance(ref.minusYears(age).minusDays(rnd.nextInt(365)));
            c.setTelephone(String.format("06%08d", rnd.nextInt(100_000_000)));
            c.setAdresse("N° " + (1 + rnd.nextInt(200)) + ", " + RUES[rnd.nextInt(RUES.length)] + ", " + VILLES[rnd.nextInt(VILLES.length)]);
            c.setNumeroPermis(String.format("%02d/%06d", 1 + rnd.nextInt(99), rnd.nextInt(1_000_000)));
            utilisateurs.add(c);
            clients.add(c);
            // ≈ 15 % de clients « à risque » (un peu plus fréquents chez les jeunes) ; le client de démo est fiable
            double pRisque = jeune ? 0.22 : 0.135;
            if (i > 0 && rnd.nextDouble() < pRisque) {
                clientsARisque.add(c.getId());
            }
        }
    }

    private static void remplir(Utilisateur u, long id, String nom, String prenom, String email, String hash, LocalDateTime creeLe) {
        u.setId(id);
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(email);
        u.setMotDePasseHash(hash);
        u.setActif(true);
        u.setCreeLe(creeLe);
    }

    private void creerFlotte() {
        Set<String> immatriculations = new HashSet<>();
        String[] lettres = {"A", "B", "D", "H", "W", "E"};
        long id = 1;
        for (ModeleFlotte m : FLOTTE) {
            for (int k = 0; k < m.exemplaires(); k++) {
                Vehicule v = new Vehicule();
                v.setId(id++);
                v.setMarque(m.marque());
                v.setModele(m.modele());
                String immat;
                do {
                    immat = String.format("%05d-%s-%d", 10_000 + rnd.nextInt(90_000), lettres[rnd.nextInt(lettres.length)], 1 + rnd.nextInt(80));
                } while (!immatriculations.add(immat));
                v.setImmatriculation(immat);
                v.setCarburant(m.carburant());
                v.setBoite(m.boite());
                v.setNbPlaces(m.places());
                v.setTarifJournalier(BigDecimal.valueOf(m.tarif()).setScale(2));
                v.setKilometrage(5_000 + rnd.nextInt(60_000));
                v.setStatut(StatutVehicule.DISPONIBLE);
                v.setPhoto(PhotosVehicules.pour(m.marque(), m.modele()));
                v.setCategorie(categorie(m.categorie()));
                vehicules.add(v);
                libreA.put(v.getId(), debut);
                kmDepuisRevision.put(v.getId(), rnd.nextInt(REVISION_TOUS_LES_KM));
            }
        }
        // Deux véhicules seront en maintenance le jour J : on ne leur donne aucune location récente.
        reservesPourMaintenance.add(vehicules.get(1).getId());
        reservesPourMaintenance.add(vehicules.stream().filter(v -> v.getCategorie().getLibelle().equals("SUV"))
                .skip(1).findFirst().orElseThrow().getId());
    }

    // ------------------------------------------------------------------ activité

    /** Demandes de location par jour : été, week-end, fêtes de fin d'année et légère croissance. */
    private double demandeMoyenne(LocalDate d) {
        double base = 1.60;
        Month m = d.getMonth();
        double saison;
        switch (m) {
            case JULY: case AUGUST: saison = 1.9; break;
            case JUNE: saison = 1.4; break;
            case DECEMBER: saison = 1.25; break;
            case APRIL: saison = 1.15; break;
            case JANUARY: case FEBRUARY: case NOVEMBER: saison = 0.8; break;
            default: saison = 1.0;
        }
        double semaine = (d.getDayOfWeek() == DayOfWeek.FRIDAY || d.getDayOfWeek() == DayOfWeek.SATURDAY) ? 1.45 : 1.0;
        double croissance = 1.0 + 0.15 * ChronoUnit.DAYS.between(debut, d) / 730.0;
        return base * saison * semaine * croissance;
    }

    private void creerDemande(LocalDate d) {
        boolean ete = estEte(d);
        Client client = clients.get(rnd.nextInt(clients.size()));
        int duree = tirerDuree(ete);
        Vehicule v = vehiculeLibre(tirerCategorie(d, ete), d);
        if (v == null) {
            v = vehiculeLibre(null, d);
        }
        if (v == null) {
            return; // flotte complète ce jour-là : demande perdue
        }

        int delai = tirerDelai(ete);
        if (d.isAfter(ref)) {
            delai = Math.max(delai, (int) ChronoUnit.DAYS.between(ref, d) + rnd.nextInt(5));
        }
        LocalDateTime creation = d.minusDays(delai).atTime(8 + rnd.nextInt(12), rnd.nextInt(60), rnd.nextInt(60));

        Reservation r = new Reservation();
        r.setId((long) reservations.size() + 1);
        r.setClient(client);
        r.setVehicule(v);
        r.setDateDebut(d);
        r.setDateFin(d.plusDays(duree));
        r.setDateCreation(creation);
        r.setEquipements(tirerEquipements(v));
        reservations.add(r);

        if (rnd.nextDouble() < 0.05) {
            r.setStatut(StatutReservation.ANNULEE); // ne bloque pas le véhicule
            return;
        }
        boolean pasEncorePassee = !d.isBefore(ref) || (d.equals(ref.minusDays(1)) && rnd.nextDouble() < 0.3);
        if (pasEncorePassee) {
            r.setStatut(StatutReservation.CONFIRMEE);
            libreA.put(v.getId(), r.getDateFin().plusDays(1));
            return;
        }
        r.setStatut(StatutReservation.CONVERTIE);
        demarrerLocation(r, client, v, duree, delai);
    }

    private void demarrerLocation(Reservation r, Client client, Vehicule v, int duree, int delai) {
        Location l = new Location();
        l.setId((long) locations.size() + 1);
        l.setReservation(r);
        l.setAgent(agents.get(rnd.nextInt(agents.size())));
        l.setDateDepart(r.getDateDebut());
        l.setDateRetourPrevue(r.getDateFin());
        l.setKmDepart(v.getKilometrage());
        l.setCarburantDepart(rnd.nextDouble() < 0.85 ? 100 : 75);
        locations.add(l);

        LocalDate reelle = r.getDateFin();
        if (rnd.nextDouble() < probabiliteRetard(client, r, duree, delai)) {
            double t = rnd.nextDouble();
            reelle = reelle.plusDays(t < 0.6 ? 1 : t < 0.85 ? 2 : 3 + rnd.nextInt(3));
        } else if (duree >= 3 && rnd.nextDouble() < 0.08) {
            reelle = reelle.minusDays(1); // retour anticipé
        }
        // Retard sur une location censée finir ces 5 derniers jours : le client n'a pas encore rendu
        // le véhicule à la date J → location EN COURS et EN RETARD (lignes rouges de la démo).
        boolean finRecente = r.getDateFin().isBefore(ref) && !r.getDateFin().isBefore(ref.minusDays(6));
        if (finRecente && (reelle.isAfter(r.getDateFin()) || rnd.nextDouble() < 0.35)) {
            reelle = ref.plusDays(2);
        }

        if (reelle.isBefore(ref)) {
            long joursRoules = Math.max(1, ChronoUnit.DAYS.between(l.getDateDepart(), reelle));
            int parJour = v.getCategorie().getLibelle().equals("Utilitaire") ? 90 + rnd.nextInt(160) : 60 + rnd.nextInt(170);
            int km = (int) (joursRoules * parJour);
            l.setDateRetourReelle(reelle);
            l.setKmRetour(l.getKmDepart() + km);
            l.setCarburantRetour(10 + rnd.nextInt(91));
            l.setStatut(StatutLocation.TERMINEE);
            v.setKilometrage(l.getKmRetour());
            kmDepuisRevision.merge(v.getId(), km, Integer::sum);

            Facture f = FacturationMetierImpl.calculer(l, TVA, TAUX_RETARD);
            f.setId((long) factures.size() + 1);
            factures.add(f);
        } else {
            l.setStatut(StatutLocation.EN_COURS); // pas encore rendue à la date de référence
        }
        LocalDate libre = (reelle.isAfter(r.getDateFin()) ? reelle : r.getDateFin()).plusDays(1);
        libreA.put(v.getId(), libre);

        if (l.getStatut() == StatutLocation.TERMINEE && kmDepuisRevision.get(v.getId()) > REVISION_TOUS_LES_KM) {
            planifierRevision(v, libre);
        }
    }

    /** Le modèle de vérité terrain du retard (que le modèle ML doit retrouver). */
    private double probabiliteRetard(Client c, Reservation r, int duree, int delai) {
        double p = 0.03;
        if (clientsARisque.contains(c.getId())) {
            p += 0.30;
        }
        if (c.ageA(r.getDateDebut()) < 25) {
            p += 0.20;
        }
        if (duree >= 8) {
            p += 0.18;
        } else if (duree >= 4) {
            p += 0.07;
        }
        DayOfWeek jour = r.getDateDebut().getDayOfWeek();
        if (jour == DayOfWeek.SATURDAY || jour == DayOfWeek.SUNDAY) {
            p += 0.05;
        }
        if (delai <= 1) {
            p += 0.12;
        }
        if (estEte(r.getDateDebut())) {
            p += 0.04;
        }
        return Math.min(p, 0.9);
    }

    private void planifierRevision(Vehicule v, LocalDate jour) {
        if (!jour.plusDays(4).isBefore(ref)) {
            return;
        }
        int duree = 1 + rnd.nextInt(3);
        Maintenance m = new Maintenance();
        m.setId((long) maintenances.size() + 1);
        m.setVehicule(v);
        m.setDateDebut(jour);
        m.setDateFin(jour.plusDays(duree));
        String type = TYPES_REVISION[rnd.nextInt(TYPES_REVISION.length)];
        m.setType(type);
        m.setCout(BigDecimal.valueOf(400 + rnd.nextInt(2_200)).setScale(2));
        m.setKilometrage(v.getKilometrage());
        m.setDescription(type + " périodique (" + REVISION_TOUS_LES_KM + " km)");
        maintenances.add(m);
        kmDepuisRevision.put(v.getId(), 0);
        libreA.put(v.getId(), m.getDateFin().plusDays(1));
    }

    private void cloturerEtat() {
        Set<Long> loues = locations.stream()
                .filter(l -> l.getStatut() == StatutLocation.EN_COURS)
                .map(l -> l.getReservation().getVehicule().getId())
                .collect(Collectors.toSet());
        for (Vehicule v : vehicules) {
            if (loues.contains(v.getId())) {
                v.setStatut(StatutVehicule.LOUE);
            } else if (reservesPourMaintenance.contains(v.getId())) {
                v.setStatut(StatutVehicule.EN_MAINTENANCE);
                Maintenance m = new Maintenance();
                m.setId((long) maintenances.size() + 1);
                m.setVehicule(v);
                m.setDateDebut(ref.minusDays(2));
                m.setType(v.getCategorie().getLibelle().equals("SUV") ? "Carrosserie" : "Embrayage");
                m.setKilometrage(v.getKilometrage());
                m.setDescription(v.getCategorie().getLibelle().equals("SUV")
                        ? "Choc arrière constaté au retour, réparation en cours" : "Embrayage qui patine, pièce commandée");
                maintenances.add(m);
            }
        }
    }

    // ------------------------------------------------------------------ tirages

    private Vehicule vehiculeLibre(String libelleCategorie, LocalDate d) {
        List<Vehicule> candidats = new ArrayList<>();
        for (Vehicule v : vehicules) {
            boolean bonneCategorie = libelleCategorie == null || v.getCategorie().getLibelle().equals(libelleCategorie);
            boolean reserve = reservesPourMaintenance.contains(v.getId()) && !d.isBefore(ref.minusDays(40));
            if (bonneCategorie && !reserve && !libreA.get(v.getId()).isAfter(d)) {
                candidats.add(v);
            }
        }
        return candidats.isEmpty() ? null : candidats.get(rnd.nextInt(candidats.size()));
    }

    private String tirerCategorie(LocalDate d, boolean ete) {
        boolean semaine = d.getDayOfWeek().getValue() <= 4;
        double[] poids = {0.34, 0.20, 0.14, ete ? 0.40 : 0.20, semaine ? 0.16 : 0.12};
        String[] libelles = {"Citadine", "Compacte", "Berline", "SUV", "Utilitaire"};
        return libelles[tirerIndex(poids)];
    }

    private int tirerDuree(boolean ete) {
        double t = rnd.nextDouble();
        double court = ete ? 0.35 : 0.48;
        if (t < court) {
            return 1 + rnd.nextInt(3);
        }
        if (t < court + 0.37) {
            return 4 + rnd.nextInt(4);
        }
        if (t < 0.97) {
            return 8 + rnd.nextInt(7);
        }
        return 15 + rnd.nextInt(7);
    }

    private int tirerDelai(boolean ete) {
        double t = rnd.nextDouble();
        if (t < (ete ? 0.18 : 0.32)) {
            return rnd.nextInt(2);
        }
        if (t < 0.75) {
            return 2 + rnd.nextInt(13);
        }
        return 15 + rnd.nextInt(31);
    }

    private Set<Equipement> tirerEquipements(Vehicule v) {
        int n = tirerIndex(new double[] {0.55, 0.30, 0.12, 0.03});
        List<Equipement> pool = new ArrayList<>(equipements);
        Set<Equipement> choix = new LinkedHashSet<>();
        if (n > 0 && v.getCategorie().getLibelle().equals("SUV") && rnd.nextDouble() < 0.5) {
            choix.add(equipements.get(1)); // siège enfant, fréquent avec les SUV familiaux
        }
        while (choix.size() < n) {
            choix.add(pool.get(rnd.nextInt(pool.size())));
        }
        return choix;
    }

    private int tirerIndex(double[] poids) {
        double total = 0;
        for (double p : poids) {
            total += p;
        }
        double t = rnd.nextDouble() * total;
        for (int i = 0; i < poids.length; i++) {
            t -= poids[i];
            if (t < 0) {
                return i;
            }
        }
        return poids.length - 1;
    }

    private int poisson(double lambda) {
        double l = Math.exp(-lambda);
        double p = 1;
        int k = 0;
        do {
            k++;
            p *= rnd.nextDouble();
        } while (p > l);
        return k - 1;
    }

    private static boolean estEte(LocalDate d) {
        return d.getMonth() == Month.JUNE || d.getMonth() == Month.JULY || d.getMonth() == Month.AUGUST;
    }

    private Categorie categorie(String libelle) {
        return categories.stream().filter(c -> c.getLibelle().equals(libelle)).findFirst().orElseThrow();
    }

    private static String slug(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }

    // ------------------------------------------------------------------ écriture SQL

    public void ecrire(Path sortie) throws IOException {
        if (sortie.toAbsolutePath().getParent() != null) {
            Files.createDirectories(sortie.toAbsolutePath().getParent());
        }
        try (Writer w = Files.newBufferedWriter(sortie, StandardCharsets.UTF_8)) {
            w.write("-- =============================================================================\n");
            w.write("--  Car Rental Agency Management — données de démonstration (seed)\n");
            w.write("--  Généré par ma.uir.awd.seed.GenerateurDonnees, date de référence " + ref + "\n");
            w.write("--  " + locations.size() + " locations sur 2 ans (" + debut + " → " + ref + ")\n");
            w.write("--  À exécuter APRÈS sql/schema.sql. Comptes de démo :\n");
            w.write("--    admin@agence.ma / admin123 · agent1@agence.ma / agent123 · client@mail.ma / client123\n");
            w.write("-- =============================================================================\n\n");
            w.write("USE car_rental;\nSET NAMES utf8mb4;\nSET FOREIGN_KEY_CHECKS = 0;\n");
            for (String t : List.of("facture", "location", "reservation_equipement", "reservation", "maintenance",
                    "vehicule", "categorie", "equipement", "client", "agent", "administrateur", "utilisateur",
                    "parametres", "modele_ml")) {
                w.write("TRUNCATE TABLE " + t + ";\n");
            }
            w.write("SET FOREIGN_KEY_CHECKS = 1;\nSTART TRANSACTION;\n\n");

            inserer(w, "parametres", "id, taux_tva, taux_retard", List.of(liste(1, TVA, TAUX_RETARD)));

            List<String> lignes = new ArrayList<>();
            for (Categorie c : categories) {
                lignes.add(liste(c.getId(), c.getLibelle(), c.getDescription()));
            }
            inserer(w, "categorie", "id, libelle, description", lignes);

            lignes = new ArrayList<>();
            for (Equipement e : equipements) {
                lignes.add(liste(e.getId(), e.getLibelle(), e.getPrixJournalier()));
            }
            inserer(w, "equipement", "id, libelle, prix_journalier", lignes);

            lignes = new ArrayList<>();
            List<String> lignesClient = new ArrayList<>();
            List<String> lignesAgent = new ArrayList<>();
            List<String> lignesAdmin = new ArrayList<>();
            for (Utilisateur u : utilisateurs) {
                lignes.add(liste(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getMotDePasseHash(),
                        u.getRole().name(), u.isActif(), u.getCreeLe()));
                if (u instanceof Client) {
                    Client c = (Client) u;
                    lignesClient.add(liste(c.getId(), c.getTelephone(), c.getAdresse(), c.getNumeroPermis(), c.getDateNaissance()));
                } else if (u instanceof Agent) {
                    lignesAgent.add(liste(u.getId(), ((Agent) u).getMatricule()));
                } else {
                    lignesAdmin.add(liste(u.getId()));
                }
            }
            inserer(w, "utilisateur", "id, nom, prenom, email, mot_de_passe_hash, role, actif, cree_le", lignes);
            inserer(w, "administrateur", "id", lignesAdmin);
            inserer(w, "agent", "id, matricule", lignesAgent);
            inserer(w, "client", "id, telephone, adresse, numero_permis, date_naissance", lignesClient);

            lignes = new ArrayList<>();
            for (Vehicule v : vehicules) {
                lignes.add(liste(v.getId(), v.getMarque(), v.getModele(), v.getImmatriculation(), v.getCarburant().name(),
                        v.getBoite().name(), v.getNbPlaces(), v.getTarifJournalier(), v.getKilometrage(), v.getPhoto(),
                        v.getStatut().name(), v.getCategorie().getId()));
            }
            inserer(w, "vehicule", "id, marque, modele, immatriculation, carburant, boite, nb_places, tarif_journalier, "
                    + "kilometrage, photo, statut, categorie_id", lignes);

            lignes = new ArrayList<>();
            for (Maintenance m : maintenances) {
                lignes.add(liste(m.getId(), m.getDateDebut(), m.getDateFin(), m.getType(), m.getCout(), m.getKilometrage(),
                        m.getDescription(), m.getVehicule().getId()));
            }
            inserer(w, "maintenance", "id, date_debut, date_fin, type, cout, kilometrage, description, vehicule_id", lignes);

            lignes = new ArrayList<>();
            List<String> jointures = new ArrayList<>();
            for (Reservation r : reservations) {
                lignes.add(liste(r.getId(), r.getDateDebut(), r.getDateFin(), r.getDateCreation(), r.getStatut().name(),
                        r.getClient().getId(), r.getVehicule().getId()));
                for (Equipement e : r.getEquipements()) {
                    jointures.add(liste(r.getId(), e.getId()));
                }
            }
            inserer(w, "reservation", "id, date_debut, date_fin, date_creation, statut, client_id, vehicule_id", lignes);
            inserer(w, "reservation_equipement", "reservation_id, equipement_id", jointures);

            lignes = new ArrayList<>();
            for (Location l : locations) {
                lignes.add(liste(l.getId(), l.getDateDepart(), l.getDateRetourPrevue(), l.getDateRetourReelle(),
                        l.getKmDepart(), l.getKmRetour(), l.getCarburantDepart(), l.getCarburantRetour(),
                        l.getStatut().name(), l.getReservation().getId(), l.getAgent().getId()));
            }
            inserer(w, "location", "id, date_depart, date_retour_prevue, date_retour_reelle, km_depart, km_retour, "
                    + "carburant_depart, carburant_retour, statut, reservation_id, agent_id", lignes);

            lignes = new ArrayList<>();
            for (Facture f : factures) {
                lignes.add(liste(f.getId(), f.getNumero(), f.getDateEmission(), f.getNbJours(), f.getJoursRetard(),
                        f.getMontantLocation(), f.getMontantOptions(), f.getPenalites(), f.getMontantHT(), f.getTauxTva(),
                        f.getMontantTva(), f.getMontantTTC(), f.getLocation().getId()));
            }
            inserer(w, "facture", "id, numero, date_emission, nb_jours, jours_retard, montant_location, montant_options, "
                    + "penalites, montant_ht, taux_tva, montant_tva, montant_ttc, location_id", lignes);

            w.write("COMMIT;\n");
        }
    }

    private static void inserer(Writer w, String table, String colonnes, List<String> lignes) throws IOException {
        for (int i = 0; i < lignes.size(); i += 400) {
            w.write("INSERT INTO " + table + " (" + colonnes + ") VALUES\n");
            List<String> paquet = lignes.subList(i, Math.min(lignes.size(), i + 400));
            w.write(String.join(",\n", paquet));
            w.write(";\n");
        }
        w.write("\n");
    }

    private static String liste(Object... valeurs) {
        StringJoiner sj = new StringJoiner(", ", "(", ")");
        for (Object v : valeurs) {
            sj.add(sql(v));
        }
        return sj.toString();
    }

    private static String sql(Object v) {
        if (v == null) {
            return "NULL";
        }
        if (v instanceof Boolean) {
            return (Boolean) v ? "b'1'" : "b'0'";
        }
        if (v instanceof Number) {
            return v instanceof BigDecimal ? ((BigDecimal) v).toPlainString() : v.toString();
        }
        if (v instanceof LocalDateTime) {
            return "'" + ((LocalDateTime) v).format(DATE_HEURE) + "'";
        }
        if (v instanceof LocalDate) {
            return "'" + v + "'";
        }
        return "'" + v.toString().replace("\\", "\\\\").replace("'", "''") + "'";
    }

    /** Locations générées (utilisé par les tests du composant ML, sans base de données). */
    public List<Location> getLocations() {
        return locations;
    }

    // ------------------------------------------------------------------ résumé

    private void afficherResume(Path sortie) {
        long terminees = locations.stream().filter(l -> l.getStatut() == StatutLocation.TERMINEE).count();
        long retards = locations.stream().filter(Location::isTermineeEnRetard).count();
        long enCours = locations.size() - terminees;
        long enRetard = locations.stream()
                .filter(l -> l.getStatut() == StatutLocation.EN_COURS && l.getDateRetourPrevue().isBefore(ref)).count();
        Map<String, Long> parStatut = reservations.stream()
                .collect(Collectors.groupingBy(r -> r.getStatut().name(), TreeMap::new, Collectors.counting()));
        System.out.println("seed écrit dans " + sortie.toAbsolutePath());
        System.out.println("  période            : " + debut + " → " + ref);
        System.out.println("  clients            : " + clients.size() + " (dont " + clientsARisque.size() + " à risque)");
        System.out.println("  véhicules          : " + vehicules.size());
        System.out.println("  réservations       : " + reservations.size() + " " + parStatut);
        System.out.println("  locations          : " + locations.size() + " (terminées " + terminees + ", en cours "
                + enCours + " dont " + enRetard + " en retard)");
        System.out.printf("  taux de retard     : %.1f %%%n", 100.0 * retards / Math.max(1, terminees));
        System.out.println("  factures           : " + factures.size());
        System.out.println("  maintenances       : " + maintenances.size());
        if (terminees < 1000) {
            throw new IllegalStateException("Moins de 1 000 locations terminées : " + terminees);
        }
    }
}
