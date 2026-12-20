# Car Rental Agency Management — Projet AWD (JEE)

Application web de gestion d'une agence de location de voitures : 3 rôles (client, agent, administrateur),
flotte et maintenance, réservation avec détection de conflits, pick-up et retour, facture automatique,
tableau de bord du chiffre d'affaires et prédiction du risque de retard (machine learning).

**Pile :** JDK 17 · Maven (war) · Tomcat 9 · Struts 2 (6.12.0, javax) · JSP + JSTL + EL (zéro scriptlet) ·
Hibernate 5.6.15 + MySQL 8 · jBCrypt · Smile 3.1.1 · Bootstrap 5 + Chart.js · Montserrat.

## Installation (seule étape manuelle : l'import de la base)

```bash
mysql -u root -p < sql/schema.sql          # crée car_rental (+ car_rental_test pour les tests), InnoDB utf8mb4
mysql -u root -p car_rental < sql/seed.sql # 2 ans d'historique : 320 clients, 39 véhicules, ~1 600 locations
mvn package                                # → target/car-rental.war (les tests DAO sont ignorés si MySQL est absent)
```

Copier `target/car-rental.war` dans `webapps/` de Tomcat 9 puis ouvrir <http://localhost:8080/car-rental/>.

Identifiants MySQL : `root` sans mot de passe par défaut (`src/main/resources/hibernate.cfg.xml`), ou sans recompiler
via les options JVM de Tomcat : `-Ddb.url=… -Ddb.user=… -Ddb.password=…`.
Les tests acceptent les mêmes propriétés : `mvn package -Ddb.password=secret`.

Au premier démarrage, le modèle ML est entraîné sur l'historique (quelques secondes) et enregistré dans
`~/car-rental-ml/` (chemin réglable dans `application.properties`) ; ensuite il est simplement rechargé.

## Comptes de démonstration

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | admin@agence.ma | admin123 |
| Agent | agent1@agence.ma (agent2, agent3) | agent123 |
| Client | client@mail.ma | client123 |

## Avant la soutenance : régénérer le seed à la date du jour

Les données sont datées par rapport à une date de référence (aujourd'hui = fin de l'historique, avec des
pick-up du jour et des locations **en retard**). Pour une démo un autre jour :

```bash
mvn -q compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt
java -cp "target/classes;$(cat target/cp.txt)" ma.uir.awd.seed.GenerateurDonnees sql/seed.sql 2027-01-15
mysql -u root -p < sql/schema.sql && mysql -u root -p car_rental < sql/seed.sql
```

(Sous Linux/macOS, remplacer `;` par `:` dans le classpath.) Supprimer ensuite `~/car-rental-ml/` ou cliquer
« Réentraîner » dans *Modèle ML* pour que le modèle corresponde aux nouvelles données.

## Scénario de démo (≈ 5 min)

1. **Client** : Rechercher → choisir des dates → Réserver avec GPS → *Mes réservations*. Réserver le même
   véhicule sur la même période → refus « déjà réservé » (détection de conflit).
2. **Agent** : *Pick-up* → Démarrer → badge violet **« Prédiction : risque … (xx %) »** → valider (km, carburant).
   *Locations en cours* : lignes rouges « EN RETARD · retard de N j ». Enregistrer un retour → facture.
   *Flotte* → mettre un véhicule en maintenance (il disparaît de la recherche).
3. **Admin** : *Tableau de bord* (CA par mois et par catégorie, Chart.js) → *Paramètres* (TVA, pénalité)
   → *Modèle ML* (F1 face aux baselines, bouton Réentraîner) → *Utilisateurs*.

## Tests

`mvn test` : 38 tests JUnit 5.

- **Métier** (sans base, avec de faux DAO) : facture (exemple du cahier : 1 890 HT / 378 TVA / 2 268 TTC), conflits, statuts automatiques, BCrypt.
- **DAO** sur `car_rental_test` : héritage JOINED, one-to-many, many-to-many, HQL paramétrées, CA par mois.
- **Schéma** : `hbm2ddl=validate` contre `car_rental`.
- **ML** : au moins 1 000 locations sur 2 ans, split 80/20, le modèle bat les 2 baselines, sauvegarde/rechargement, absence de fuite de données.

## Structure

```
sql/            schema.sql · seed.sql
docs/           rapport-technique.md · uml/*.puml
src/main/java/ma/uir/awd/
  model/        13 entités + enums          dao/ (+ impl/)   10 DAO, HQL paramétrées
  metier/       interfaces + exceptions     metier/impl/     règles métier
  metier/ml/    features, entraînement, prédiction (Smile)
  web/          actions Struts, intercepteurs (transaction, rôles, CSRF), listener de démarrage
  util/         HibernateUtil, Fabrique, Tx, AppConfig     seed/  GenerateurDonnees
src/main/webapp/WEB-INF/jsp/   pages par rôle (client/, agent/, admin/)
```
