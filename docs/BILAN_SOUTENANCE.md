# Bilan de soutenance — Car Rental Agency Management (Projet AWD, JEE)

État mesuré le 20/12/2026 (soir, base MySQL locale `car_rental`). Toutes les valeurs ci-dessous viennent du code, d'une requête SQL ou d'une exécution. Quand une valeur n'a pas pu être mesurée, c'est indiqué « non mesuré ».

---

## 1. Versions (lues dans `pom.xml`)

| Élément | Version |
|---|---|
| Java (`maven.compiler.release`) | 17 |
| Struts 2 (`struts2-core`) | 6.12.0 |
| Hibernate (`hibernate-core`) | 5.6.15.Final |
| MySQL Connector/J (`mysql-connector-j`) | 8.4.0 |
| Smile (`smile-core`) | 3.1.1 |
| jBCrypt | 0.4 |
| JUnit Jupiter | 5.10.2 |
| Servlet API / JSP API / JSTL | 4.0.1 / 2.3.3 / 1.2 (javax, Tomcat 9) |
| log4j-core | 2.24.3 |

Packaging : `war` (`mvn package` → `target/car-rental.war`). Serveur cible : Tomcat 9.0.121. Dialecte : `MySQL8Dialect`, `hbm2ddl.auto = validate`.

---

## 2. Fonctionnalités implémentées par rôle

Les actions sont déclarées dans `src/main/resources/struts.xml` (46 actions). Les JSP sont dans `src/main/webapp/WEB-INF/jsp/`.

### Public (sans connexion)
| Fonction | Action(s) | JSP |
|---|---|---|
| Accueil + formulaire de recherche | `accueil` | `accueil.jsp` |
| Connexion / déconnexion | `connexion`, `connecter`, `deconnexion` | `login.jsp` |
| Inscription client (validation serveur) | `inscription`, `inscrire` | `inscription.jsp` |
| Recherche de véhicules disponibles sur une période (filtres catégorie, carburant, boîte, prix, texte) | `recherche` | `recherche.jsp` |

### Client (`/client`, rôle CLIENT)
| Fonction | Action(s) | JSP |
|---|---|---|
| Formulaire de réservation, options (équipements), estimation du prix | `reservation` | `client/reservation.jsp` |
| Réservation avec contrôle de conflit (message « déjà réservé sur une partie de cette période ») | `reserver` | `client/reservation.jsp` |
| Mes réservations, annulation | `mesReservations`, `annuler` | `client/reservations.jsp` |
| Mes factures, détail d'une facture (contrôle que la facture appartient au client) | `mesFactures`, `facture` | `client/factures.jsp`, `facture.jsp` |

### Agent (`/agent`, rôle AGENT)
| Fonction | Action(s) | JSP |
|---|---|---|
| Pick-ups du jour | `pickups` | `agent/pickups.jsp` |
| Pick-up : état du véhicule + badge violet « Prédiction » du risque de retard | `pickup`, `demarrer` | `agent/pickup.jsp` |
| Locations en cours (ligne rouge + « retard de N j » si dépassement) | `enCours` | `agent/enCours.jsp` |
| Retour : km, carburant, date → facture (jours, options, pénalités, TVA) | `retour`, `enregistrerRetour`, `facture` | `agent/retour.jsp`, `facture.jsp` |
| Mes locations | `mesLocations` | `agent/mesLocations.jsp` |
| Flotte : CRUD véhicules (photo, statut coloré) | `flotte`, `vehicule`, `enregistrerVehicule`, `supprimerVehicule` | `agent/flotte.jsp`, `agent/vehicule.jsp` |
| Maintenance : début / fin, historique | `maintenance`, `demarrerMaintenance`, `terminerMaintenance` | `agent/maintenance.jsp` |

### Administrateur (`/admin`, rôle ADMIN)
| Fonction | Action(s) | JSP |
|---|---|---|
| Tableau de bord : CA HT par mois (Chart.js), CA par catégorie, flotte, locations en retard, F1 du modèle | `tableauDeBord` | `admin/tableauDeBord.jsp` |
| Utilisateurs : CRUD, activation | `utilisateurs`, `utilisateur`, `enregistrerUtilisateur`, `activerUtilisateur`, `supprimerUtilisateur` | `admin/utilisateurs.jsp`, `admin/utilisateur.jsp` |
| Catégories, équipements | `categories`, `enregistrerCategorie`, `supprimerCategorie`, `equipements`, `enregistrerEquipement`, `supprimerEquipement` | `admin/categories.jsp`, `admin/equipements.jsp` |
| Paramètres (TVA, taux de pénalité de retard) | `parametres`, `enregistrerParametres` | `admin/parametres.jsp` |
| Pilotage ML : métriques, baselines, importances, réentraînement, historique | `modele`, `reentrainer` | `admin/modele.jsp` |
| Historique des locations | `historique`, `facture` | `admin/historique.jsp`, `facture.jsp` |

Pages transverses : `interdit.jsp` (403), `erreur.jsp`, `erreur-metier.jsp`.

---

## 3. Écarts par rapport à CLAUDE.md et `docs/uml`

- **CLAUDE.md** : il n'y a pas de fichier `CLAUDE.md` dans le projet. La comparaison est donc faite avec les diagrammes `docs/uml/*.puml` et le plan PDF du projet.
- **Entités** : les 12 entités du diagramme `01-entites.puml` existent dans `ma.uir.awd.model`, avec les mêmes noms et les mêmes attributs (Utilisateur → Client / Agent / Administrateur en JOINED, Categorie, Vehicule, Maintenance, Equipement, Reservation, Location, Facture, Parametres, ModeleML). Aucune entité supprimée ou renommée.
- **Ajouts** :
  - `CritereRecherche` (objet de recherche, pas une entité persistée).
  - Statut « EN RETARD » : **calculé** (location `EN_COURS` et date du jour > retour prévu), pas une valeur de l'enum `StatutLocation`. C'est conforme au diagramme d'états, mais à préciser à l'oral.
  - Précision, rappel, seuil et importances des variables du modèle ML : enregistrés dans le fichier `.ser` du modèle, **pas** dans la table `modele_ml` (qui garde F1 modèle, F1 baseline, accuracy, tailles train/test, comme dans l'UML).
  - Jeton anti-CSRF (intercepteur `csrf`) et intercepteur `transaction` : ajoutés dans la couche web, absents des diagrammes.
  - Colonne `photo` des véhicules remplie : 38 véhicules sur 39 ont une photo locale (`img/vehicules/`, Wikimedia Commons).
- **Règles métier** : identiques au plan (pas de chevauchement de réservations actives, pénalité de retard, TVA paramétrable, véhicule en maintenance non réservable).

---

## 4. Composant ML

| Élément | Valeur |
|---|---|
| Tâche | Classification binaire : au pick-up, la location se terminera-t-elle en retard ? |
| Algorithme | Random Forest, Smile 3.1.1, 200 arbres |
| Variables (features) | dureePrevue, moisDepart, jourSemaine, weekend, ageClient, nbLocationsPassees, tauxRetardClient, nbEquipements, delaiReservation, categorie |
| Données | locations terminées : 1 588 |
| Split | temporel 80 / 20 (le test = les départs les plus récents) |
| Taille train / test | 1 270 / 318 |
| Seuil de décision | 0,150 (choisi sur une validation interne) |
| Taux de retard réel sur le test | 23,9 % |

Le modèle a été réentraîné depuis l'écran admin le 21/12/2026 à 00:04 (dernier entraînement). Chiffres recopiés depuis `/admin/modele` :

| Modèle (jeu de test) | Précision | Rappel | F1 |
|---|---|---|---|
| **Random Forest** | **0,365** | **0,658** | **0,469** |
| Baseline règle « client déjà en retard une fois » | 0,299 | 0,724 | 0,423 |
| Baseline classe majoritaire (« jamais en retard ») | non définie (aucune prédiction positive) | 0,000 | 0,000 |

Accuracy du modèle : 0,645. Le modèle bat la meilleure baseline en F1 (0,469 contre 0,423).

Importance des variables : ageClient 24,0 %, delaiReservation 18,4 %, dureePrevue 13,7 %, moisDepart 13,2 %, jourSemaine 9,2 %, tauxRetardClient 7,3 %, nbLocationsPassees 7,3 %, categorie 3,5 %, nbEquipements 2,4 %, weekend 1,1 %.

Les trois entraînements enregistrés dans `modele_ml` (20/12 19:43, 21/12 00:02, 21/12 00:04) donnent les mêmes chiffres (graine fixe).

---

## 5. Données de seed (requêtes SQL sur `car_rental`)

Données générées par `ma.uir.awd.seed.GenerateurDonnees` (`sql/seed.sql`, date de référence 20/12/2026). Mesures faites avant les captures d'écran ; quelques lignes de démonstration ont été ajoutées depuis (voir la note).

| Mesure | Valeur |
|---|---|
| Clients | 320 |
| Agents / administrateurs | 3 / 1 |
| Véhicules | 39 (17 disponibles, 20 loués, 2 en maintenance) |
| Catégories / équipements | 5 / 5 |
| Réservations | 1 751 (1 608 converties, 50 confirmées, 93 annulées) |
| Locations | 1 608 (1 588 terminées, 20 en cours) |
| Factures | 1 588 |
| Maintenances | 87 |
| Période couverte (départs de location) | 20/12/2024 → 19/12/2026 |
| Période des réservations (début → fin) | 20/12/2024 → 01/02/2027 |
| Retards (locations terminées rendues après la date prévue) | 379 / 1 588 = **23,9 %** |
| Locations en cours déjà en retard | 4 |
| CA total facturé | 4 708 975,00 MAD HT / 5 650 770,00 MAD TTC |

Note : les captures ont ensuite ajouté 1 réservation (n° 1752) et enregistré 1 retour (facture F-2026-001590). Recompté après les captures : 1 752 réservations, 1 608 locations (19 en cours), 1 589 factures. Pour revenir à l'état exact du seed, réimportez `sql/schema.sql` puis `sql/seed.sql`.

---

## 6. Tests

Commande `mvn test` (20/12/2026) : **BUILD SUCCESS, 38 tests, 0 échec, 0 erreur, 0 ignoré.**

| Classe | Tests |
|---|---|
| `dao.DaoIntegrationTest` (MySQL réel) | 7 |
| `dao.SchemaValidationTest` (validation du schéma Hibernate) | 1 |
| `metier.impl.AuthMetierImplTest` | 6 |
| `metier.impl.FacturationMetierImplTest` | 5 |
| `metier.impl.LocationMetierImplTest` | 6 |
| `metier.impl.ReservationMetierImplTest` | 7 |
| `metier.ml.RisqueRetardTest` | 5 |
| `web.AccueilActionTest` | 1 |

Couverture de code : non mesuré (pas de JaCoCo).

---

## 7. Conformité

| Exigence | Résultat | Preuve |
|---|---|---|
| Mots de passe BCrypt | ✔ | `AuthMetierImpl` : `BCrypt.hashpw(…, gensalt(10))` et `BCrypt.checkpw` ; hachage factice pour un e-mail inconnu (même durée de réponse) |
| Intercepteur de rôles | ✔ | `RoleInterceptor` déclaré dans `struts.xml`, appliqué aux packages `/client`, `/agent`, `/admin` ; un mauvais rôle reçoit la page 403 |
| Zéro scriptlet | ✔ | recherche de `<%=` et `<% ` dans `src/main/webapp` : **0 résultat**. Il ne reste que des directives `<%@ … %>` et des commentaires `<%-- --%>`. `web.xml` impose `scripting-invalid=true` pour `*.jsp` et `*.jspf` |
| HQL paramétré | ✔ | 27 appels `createQuery`, 27 `setParameter`. Une seule concaténation (`VehiculeDaoImpl.findDisponibles`), qui assemble des constantes ; les valeurs passent toutes par `:paramètres` |
| Validation serveur des formulaires | ✔ | `validate()` / erreurs de champ dans les actions (`ActionBase`) |
| CSRF | ✔ (en plus du plan) | `CsrfInterceptor` : un POST sans jeton reçoit une réponse 403 |
| Couleurs de statut et badge « Prédiction » | ✔ | tags `statutVehicule`, `statutLocation`, `prediction` |

---

## 8. Bonus Spring Boot

**Non fait.**

---

## 9. Difficultés rencontrées et solutions

| Difficulté | Solution |
|---|---|
| Hibernate : « missing column [dateNaissance] » à la validation du schéma | La `Configuration` historique ignorait la propriété de nommage : `setPhysicalNamingStrategy(new SnakeCaseNamingStrategy())` dans `HibernateUtil` |
| Le modèle ML faisait moins bien que la baseline (F1 0,318 contre 0,336) | Facteurs de retard du générateur rééquilibrés (âge, durée, délai, saison), split temporel, seuil choisi sur une validation : F1 0,469 contre 0,423 |
| Aucune location « en retard » dans le seed | Le générateur force quelques retours récents après la date de référence (4 locations en cours en retard) |
| Accents cassés dans le menu (« CatÃ©gories ») | Les fragments `.jspf` n'étaient pas en UTF-8 : ajout d'un `jsp-property-group` `*.jspf` en UTF-8 dans `web.xml` |
| Page pick-up en erreur 500 (`PropertyNotFoundException: seuil`) | Ajout de `getSeuil()` dans `PredictionRisque` |
| EL et tags : propriété accentuée, taglib déclarée trop tard | Propriété renommée `termineeEnRetard` ; déclarations de taglib remontées en tête des tags |
| Port 8080 déjà occupé par un autre processus Java | Tests sur un Tomcat temporaire en 8081 |
| Photos Wikimedia : tailles de vignette refusées, limite de débit (429) | Vignettes 500 px téléchargées une fois en local (`img/vehicules/`, crédits dans `CREDITS.txt`) |
| Graphique du tableau de bord peu lisible | Valeur au-dessus de chaque barre, haut arrondi, marge haute, largeur de barre limitée |

---

## 10. Captures d'écran (`docs/captures/`)

1. `1-recherche.png` — recherche de véhicules (22/12 → 25/12/2026)
2. `2-reservation-conflit.png` — message de conflit de réservation
3. `3-pickup-prediction.png` — pick-up avec le badge « Prédiction : risque élevé (17 %) »
4. `4-retour-facture.png` — retour en retard → facture F-2026-001590, 5 040,00 MAD TTC
5. `5-tableau-de-bord.png` — chiffre d'affaires HT par mois et par catégorie
6. `6-pilotage-ml.png` — écran de pilotage du modèle ML
