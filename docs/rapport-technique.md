# Rapport technique — Car Rental Agency Management

Projet de semestre Advanced Web Development (JEE), UIR 2026–2027.
Équipe : Ilias Moussaoui · [Membre 2] · [Membre 3] · [Membre 4].

## 1. Objectif et périmètre

Application web JEE sécurisée et organisée en couches (MVC, DAO, métier), avec un composant ML utile à un rôle.

Le périmètre :
- 3 rôles ;
- flotte et maintenance ;
- réservation avec détection de conflits ;
- pick-up et retour ;
- facture automatique ;
- tableau de bord du chiffre d'affaires ;
- prédiction du risque de retard.

**Critère de réussite, vérifié :** `mvn package` produit `car-rental.war`, déployable sur Tomcat 9 sans autre
étape manuelle que l'import de `sql/schema.sql` et `sql/seed.sql`.

## 2. Modélisation UML

Les diagrammes PlantUML sont dans `docs/uml/` ; on les exporte en PNG avec le plugin *PlantUML Integration*.

| Fichier | Contenu |
|---|---|
| 04-cas-utilisation.puml | Client, Agent, Administrateur ; session obligatoire sauf « Créer un compte » et « Rechercher » |
| 01-entites.puml | les 13 entités, héritage JOINED, multiplicités |
| 02-dao.puml | IGenericDao / GenericDaoImpl + 10 DAO spécifiques |
| 03-metier.puml | interfaces métier, implémentations, exceptions |
| 05-sequence-reservation.puml | POST reserver → validate() → reserver() → countConflits → save |
| 06-etats.puml | statuts du véhicule, de la réservation et de la location |

Cycle de vie des statuts :
- **Véhicule** : DISPONIBLE → LOUÉ au pick-up, puis LOUÉ → DISPONIBLE au retour (tous deux automatiques). DISPONIBLE ↔ EN_MAINTENANCE est manuel.
- **Réservation** : CONFIRMEE → CONVERTIE au pick-up, ou CONFIRMEE → ANNULEE si le client annule.
- **Location** : EN_COURS → TERMINEE au retour, ce qui génère la facture. « En retard » n'est pas un statut stocké : il est calculé (EN_COURS et aujourd'hui > date de retour prévue).

## 3. Architecture en couches

Chaque couche ne dépend que des **interfaces** de la couche du dessous.

- **Web** (`ma.uir.awd.web`) :
  - Les actions Struts 2 n'appellent que les interfaces `I…Metier`, fournies par `util.Fabrique`.
  - Pile d'intercepteurs : `exception → transaction → rôle → csrf → defaultStack`.
- **Métier** (`ma.uir.awd.metier`) :
  - Toutes les règles vivent ici : conflits, facturation, statuts, statistiques et ML.
  - Aucune dépendance à Hibernate : le métier est testé avec de faux DAO en mémoire.
- **DAO** (`ma.uir.awd.dao`) :
  - `GenericDaoImpl<T, ID>` écrit le CRUD une seule fois ; chaque DAO n'ajoute que ses propres requêtes.
  - HQL avec `setParameter` uniquement, sans aucune concaténation de saisie utilisateur.
- **Modèle** (`ma.uir.awd.model`) : 13 entités `@Entity` et des enums.

**Transactions : une par requête** (`TransactionInterceptor`).
- La session Hibernate reste ouverte pendant le rendu de la JSP, ce qui autorise le chargement LAZY.
- Un `flush` a lieu juste avant le rendu : une violation de contrainte affiche la page d'erreur au lieu d'un faux succès.
- Rollback si l'action renvoie `input` ou `erreur`, ou si elle lève une exception.

## 4. Base de données

Fichier `sql/schema.sql` : InnoDB, utf8mb4, 14 tables (13 entités + la table de jointure).

- `utilisateur` (email unique), puis `client`, `agent` et `administrateur`, dont la PK est aussi la FK vers `utilisateur` (héritage JOINED).
- `categorie` (libelle unique) 1—N `vehicule` (immatriculation unique) 1—N `maintenance` : relations **one-to-many**.
- `reservation` N—N `equipement` via `reservation_equipement (reservation_id, equipement_id)` : relation **many-to-many**.
- `location` (reservation_id unique, agent_id) 1—0..1 `facture` (location_id unique, numero unique).
- `parametres` (une ligne), `modele_ml`.
- Index `reservation (vehicule_id, date_debut, date_fin)` pour la requête de conflits.

Correspondance avec le mapping :
- Une `PhysicalNamingStrategy` traduit camelCase en snake_case.
- En démo, `hbm2ddl.auto = validate` : un test JUnit (`SchemaValidationTest`) prouve que le mapping correspond exactement au script.

## 5. Règles métier clés

**Conflit de réservation** (`IReservationDao.countConflits`) :

```sql
select count(r) from Reservation r
where r.vehicule.id = :vid and r.statut in (:actifs)
  and r.dateDebut <= :fin and r.dateFin >= :debut      -- :actifs = CONFIRMEE, CONVERTIE
```

La réservation est refusée si ce compte est supérieur à 0 ou si le véhicule est EN_MAINTENANCE (`ConflitReservationException`, `VehiculeIndisponibleException`).

**Facture** (`IFacturationMetier.calculer`) :
- nbJours = jours(départ → retour prévu), minimum 1
- location = nbJours × tarif
- options = nbJours × Σ prix des options
- retard = jours(retour prévu → retour réel), minimum 0
- pénalités = retard × tarif × tauxRetard
- HT = location + options + pénalités ; TVA = HT × tauxTva ; TTC = HT + TVA

La facture fige le taux de TVA du jour. Un test reproduit l'exemple du cahier des charges : 1 890 HT, 378 de TVA, 2 268 MAD TTC.

## 6. Sécurité

- **Mots de passe** : hachés avec jBCrypt (coût 10), jamais stockés en clair. Un hash factice est vérifié quand le compte n'existe pas, pour que la réponse prenne le même temps (on ne peut pas deviner les e-mails inscrits).
- **Session HTTP** : seul un DTO `UtilisateurSession` est stocké, sans hash ni entité. La session est renouvelée à la connexion (contre la fixation de session). Cookie HttpOnly.
- **Intercepteur de rôles** : chaque package Struts déclare ses rôles (`/client` CLIENT, `/agent` AGENT, `/admin` ADMIN). Sans session, l'utilisateur est renvoyé vers la connexion, puis ramené à la page demandée. Avec un mauvais rôle, il reçoit un 403.
- **CSRF** : jeton de session obligatoire sur chaque POST.
- **XSS** : toute donnée affichée passe par `c:out` ou `fn:escapeXml`.
- **Zéro scriptlet** : imposé par `scripting-invalid=true` dans `web.xml`, ce qui refuse toute scriptlet à la compilation de la JSP.
- **Validation serveur de chaque formulaire** : dans l'action pour les formats (dates, nombres), puis dans le métier (`ValidationException(champ, message)`). L'erreur s'affiche sous le champ concerné.
- **Injection SQL** : impossible, toutes les requêtes HQL sont paramétrées. Un test DAO vérifie qu'une saisie `' or 1=1 --` reste une simple valeur.

## 7. Composant ML : prédire le risque de retard

**Tâche** : classification binaire au moment du pick-up. Cible y = 1 si la date de retour réelle est postérieure à la date prévue.

**Données** (`seed.GenerateurDonnees` → `sql/seed.sql`) :
- 2 ans d'activité : 1 608 locations, dont 1 588 terminées ; 320 clients ; 39 véhicules.
- Taux de retard : 23,9 %.
- Motifs injectés, que le modèle doit retrouver :
  - pics de demande l'été et le week-end ;
  - SUV plus demandés en été ;
  - environ 15 % de clients « à risque » ;
  - plus de retards chez les conducteurs de moins de 25 ans, sur les longues durées et pour les réservations de dernière minute.

**Features** (10, `ExtracteurFeatures`) : dureePrevue, moisDepart, jourSemaine, weekend, catégorie (one-hot),
ageClient, nbLocationsPassees, tauxRetardClient, nbEquipements, delaiReservation.

**Pas de fuite de données** : l'historique d'un client ne compte que les locations rendues *avant* la date de départ. Un test le vérifie.

**Protocole** (`EntraineurRisque`) :
1. Lecture des locations terminées via `ILocationDao.findTerminees()`, triées par date de départ.
2. **Split temporel 80 / 20** : le test porte sur les mois les plus récents.
3. Le seuil de décision est choisi sur une validation interne (les 20 % les plus récents du train), jamais sur le test.
4. Random Forest Smile : 200 arbres, profondeur maximale 12, classe « retard » pondérée.
5. Évaluation unique sur le test, comparée à deux baselines.
6. Persistance : fichier `.ser` plus une ligne `modele_ml` avec les métriques.

**Résultats** (seed de référence au 20/12/2026, 1 270 locations en train, 318 en test) :

| Modèle | Précision | Rappel | F1 |
|---|---|---|---|
| **Random Forest** (seuil 0,150) | 0,365 | 0,658 | **0,469** |
| Règle « client déjà en retard une fois » | 0,299 | 0,724 | 0,423 |
| Classe majoritaire (« jamais en retard ») | — | 0,000 | 0,000 |

**Le modèle bat les deux baselines.**
- La classe majoritaire a une bonne accuracy (environ 76 %) mais elle est inutile, car elle ne détecte aucun retard. On compare donc le F1 de la classe « retard ». L'accuracy du modèle est de 0,645.
- Le seuil bas privilégie le rappel : rater un retard coûte plus cher à l'agence qu'une vigilance inutile.

**Importance des variables** : ageClient 24 %, delaiReservation 18 %, dureePrevue 14 %, moisDepart 13 %,
jourSemaine 9 %, puis l'historique du client (nbLocationsPassees, tauxRetardClient) et la catégorie.
Le modèle retrouve bien les motifs injectés : âge, dernière minute, longue durée et saisonnalité.
L'effet « client à risque » n'est visible qu'à travers l'historique, qui est court (environ 5 locations par client en 2 ans).

**Intégration** :
- Le modèle est chargé **une seule fois** au démarrage par un `ServletContextListener` (`DemarrageListener`), jamais réentraîné à chaque requête.
- Au pick-up, `LocationAction` appelle `IRisqueRetardMetier.predire()` et affiche un badge violet, par exemple « Prédiction : risque élevé (72 %) ».
- L'administrateur dispose d'un bouton « Réentraîner » et voit les dernières métriques à côté des baselines, avec l'historique des entraînements.

## 8. Interface (charte visuelle)

- Bootstrap 5 et Montserrat, aux couleurs de l'UIR : bleu marine et vert anis.
- Couleurs de statut : DISPONIBLE `#1B7F51`, LOUÉ `#2C6FB7`, EN MAINTENANCE `#E0A526`, EN RETARD `#B03A2E` (ligne surlignée et texte « retard de N j »), PRÉDICTION `#6C4AB6` (toujours libellée).
- Un statut n'est jamais porté par la couleur seule : le mot est toujours écrit.
- Chart.js affiche le CA HT par mois et par catégorie sur le tableau de bord, avec le tableau des valeurs en accessible.

## 9. Tests

38 tests JUnit 5, tous verts :
- métier sans base de données ;
- DAO sur `car_rental_test` (héritage, one-to-many, many-to-many, HQL, CA) ;
- validation du schéma ;
- pipeline ML complet.

Les tests qui ont besoin de MySQL sont *ignorés* (et non en échec) si le serveur est absent.

Un test de bout en bout a aussi été fait sur Tomcat 9 :
- chaque page de chaque rôle répond 200 ;
- les mauvais rôles reçoivent un 403 ;
- un POST sans jeton CSRF reçoit un 403 ;
- le parcours réservation → conflit refusé → pick-up avec prédiction → retour → facture fonctionne.

## 10. Bonus (non réalisé à ce stade)

Porter le module flotte en Spring Boot avec Spring Data JPA, en réutilisant les mêmes interfaces métier.
Spring Boot 2.7 reste en `javax.persistence` : les entités actuelles seraient reprises telles quelles.
