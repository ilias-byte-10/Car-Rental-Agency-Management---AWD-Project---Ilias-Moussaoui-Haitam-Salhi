-- =============================================================================
--  Car Rental Agency Management — schéma MySQL 8 (InnoDB, utf8mb4)
--  À exécuter une fois (IntelliJ › Database, ou : mysql -u root -p < sql/schema.sql),
--  puis charger les données : mysql -u root -p < sql/seed.sql
--
--  Hibernate tourne en hbm2ddl.auto = validate : ce script est la référence,
--  le mapping des entités doit lui correspondre exactement.
--  ATTENTION : le script recrée les tables (DROP) de la base car_rental.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS car_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- Base vide utilisée par les tests JUnit des DAO (Hibernate y crée ses tables à chaque test).
CREATE DATABASE IF NOT EXISTS car_rental_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE car_rental;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS facture;
DROP TABLE IF EXISTS location;
DROP TABLE IF EXISTS reservation_equipement;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS maintenance;
DROP TABLE IF EXISTS vehicule;
DROP TABLE IF EXISTS categorie;
DROP TABLE IF EXISTS equipement;
DROP TABLE IF EXISTS client;
DROP TABLE IF EXISTS agent;
DROP TABLE IF EXISTS administrateur;
DROP TABLE IF EXISTS utilisateur;
DROP TABLE IF EXISTS parametres;
DROP TABLE IF EXISTS modele_ml;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------- utilisateurs
-- Héritage JOINED : utilisateur contient les champs communs, chaque sous-table
-- a pour clé primaire une clé étrangère vers utilisateur.id.
CREATE TABLE utilisateur (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    nom               VARCHAR(60)  NOT NULL,
    prenom            VARCHAR(60)  NOT NULL,
    email             VARCHAR(120) NOT NULL,
    mot_de_passe_hash VARCHAR(72)  NOT NULL,
    role              VARCHAR(10)  NOT NULL,
    actif             BIT(1)       NOT NULL DEFAULT b'1',
    cree_le           DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_utilisateur_email UNIQUE (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE client (
    id             BIGINT       NOT NULL,
    telephone      VARCHAR(20),
    adresse        VARCHAR(255),
    numero_permis  VARCHAR(30),
    date_naissance DATE,
    PRIMARY KEY (id),
    CONSTRAINT fk_client_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE agent (
    id        BIGINT      NOT NULL,
    matricule VARCHAR(20),
    PRIMARY KEY (id),
    CONSTRAINT uk_agent_matricule UNIQUE (matricule),
    CONSTRAINT fk_agent_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE administrateur (
    id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_administrateur_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- flotte
CREATE TABLE categorie (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    libelle     VARCHAR(60)  NOT NULL,
    description VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT uk_categorie_libelle UNIQUE (libelle)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE vehicule (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    marque           VARCHAR(40)   NOT NULL,
    modele           VARCHAR(60)   NOT NULL,
    immatriculation  VARCHAR(20)   NOT NULL,
    carburant        VARCHAR(12)   NOT NULL,
    boite            VARCHAR(12)   NOT NULL,
    nb_places        INT           NOT NULL,
    tarif_journalier DECIMAL(10,2) NOT NULL,
    kilometrage      INT           NOT NULL,
    photo            VARCHAR(255),
    statut           VARCHAR(16)   NOT NULL,
    categorie_id     BIGINT        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_vehicule_immatriculation UNIQUE (immatriculation),
    CONSTRAINT fk_vehicule_categorie FOREIGN KEY (categorie_id) REFERENCES categorie (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE maintenance (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    date_debut  DATE          NOT NULL,
    date_fin    DATE,                      -- NULL = maintenance en cours
    type        VARCHAR(40)   NOT NULL,
    cout        DECIMAL(10,2),
    kilometrage INT           NOT NULL,
    description VARCHAR(500),
    vehicule_id BIGINT        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_maintenance_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicule (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE equipement (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    libelle         VARCHAR(60)   NOT NULL,
    prix_journalier DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- réservations
CREATE TABLE reservation (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    date_debut    DATE        NOT NULL,
    date_fin      DATE        NOT NULL,
    date_creation DATETIME(6) NOT NULL,
    statut        VARCHAR(12) NOT NULL,
    client_id     BIGINT      NOT NULL,
    vehicule_id   BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_reservation_client FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT fk_reservation_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicule (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Accélère countConflits(vehiculeId, debut, fin)
CREATE INDEX idx_reservation_vehicule_dates ON reservation (vehicule_id, date_debut, date_fin);

-- Jointure N-N : une réservation a 0..* équipements, un équipement sert dans 0..* réservations
CREATE TABLE reservation_equipement (
    reservation_id BIGINT NOT NULL,
    equipement_id  BIGINT NOT NULL,
    PRIMARY KEY (reservation_id, equipement_id),
    CONSTRAINT fk_resequip_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (id) ON DELETE CASCADE,
    CONSTRAINT fk_resequip_equipement FOREIGN KEY (equipement_id) REFERENCES equipement (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- locations et factures
CREATE TABLE location (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    date_depart        DATE        NOT NULL,
    date_retour_prevue DATE        NOT NULL,
    date_retour_reelle DATE,                -- NULL tant que EN_COURS
    km_depart          INT         NOT NULL,
    km_retour          INT,
    carburant_depart   INT         NOT NULL, -- % du réservoir
    carburant_retour   INT,
    statut             VARCHAR(10) NOT NULL,
    reservation_id     BIGINT      NOT NULL,
    agent_id           BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_location_reservation UNIQUE (reservation_id),
    CONSTRAINT fk_location_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (id),
    CONSTRAINT fk_location_agent FOREIGN KEY (agent_id) REFERENCES agent (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE facture (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    numero           VARCHAR(20)   NOT NULL,
    date_emission    DATE          NOT NULL,
    nb_jours         INT           NOT NULL,
    jours_retard     INT           NOT NULL,
    montant_location DECIMAL(10,2) NOT NULL,
    montant_options  DECIMAL(10,2) NOT NULL,
    penalites        DECIMAL(10,2) NOT NULL,
    montant_ht       DECIMAL(10,2) NOT NULL,
    taux_tva         DECIMAL(5,4)  NOT NULL, -- figé à l'émission
    montant_tva      DECIMAL(10,2) NOT NULL,
    montant_ttc      DECIMAL(10,2) NOT NULL,
    location_id      BIGINT        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_facture_numero UNIQUE (numero),
    CONSTRAINT uk_facture_location UNIQUE (location_id),
    CONSTRAINT fk_facture_location FOREIGN KEY (location_id) REFERENCES location (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- configuration
CREATE TABLE parametres (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    taux_tva    DECIMAL(5,4) NOT NULL, -- 0.2000 = 20 %
    taux_retard DECIMAL(5,2) NOT NULL, -- 1.50 = 150 % du tarif journalier par jour de retard
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE modele_ml (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    tache          VARCHAR(80)  NOT NULL,
    algorithme     VARCHAR(80)  NOT NULL,
    entraine_le    DATETIME(6)  NOT NULL,
    f1_modele      DOUBLE       NOT NULL,
    f1_baseline    DOUBLE       NOT NULL,
    accuracy       DOUBLE       NOT NULL,
    nb_train       INT          NOT NULL,
    nb_test        INT          NOT NULL,
    chemin_fichier VARCHAR(255) NOT NULL,
    actif          BIT(1)       NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Ligne de paramètres par défaut (TVA 20 %, pénalité 1,5 × tarif journalier par jour de retard)
INSERT INTO parametres (id, taux_tva, taux_retard) VALUES (1, 0.2000, 1.50);
