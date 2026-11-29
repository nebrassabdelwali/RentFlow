-- =====================================================================
-- RentFlow - schema.sql
-- Base de données MySQL 8.0.16+ (les contraintes CHECK sont appliquées
-- à partir de cette version). Moteur InnoDB obligatoire (transactions,
-- clés étrangères, verrous de ligne SELECT ... FOR UPDATE).
-- ATTENTION : ce script supprime et recrée les tables.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS rentflow
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE rentflow;

-- Ordre inverse des dépendances
DROP TABLE IF EXISTS paiements;
DROP TABLE IF EXISTS locations;
DROP TABLE IF EXISTS vehicules;
DROP TABLE IF EXISTS clients;
DROP TABLE IF EXISTS utilisateurs;
DROP TABLE IF EXISTS categories;

-- ---------------------------------------------------------------------
-- categories
-- ---------------------------------------------------------------------
CREATE TABLE categories (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nom         VARCHAR(80)  NOT NULL,
    description VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_categories_nom UNIQUE (nom)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- utilisateurs : comptes de connexion (ADMIN ou CLIENT)
-- mot_de_passe_hash : pbkdf2_sha256$<iterations>$<sel_base64>$<hash_base64>
-- ---------------------------------------------------------------------
CREATE TABLE utilisateurs (
    id                INT UNSIGNED NOT NULL AUTO_INCREMENT,
    email             VARCHAR(150) NOT NULL,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    role              VARCHAR(10)  NOT NULL,
    actif             TINYINT(1)   NOT NULL DEFAULT 1,
    date_creation     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_utilisateurs_email UNIQUE (email),
    CONSTRAINT chk_utilisateurs_role CHECK (role IN ('ADMIN', 'CLIENT')),
    CONSTRAINT chk_utilisateurs_actif CHECK (actif IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- clients : fiche client liée à un compte utilisateur (1 pour 1)
-- Un ADMIN n'a pas de fiche client.
-- ---------------------------------------------------------------------
CREATE TABLE clients (
    id             INT UNSIGNED NOT NULL AUTO_INCREMENT,
    utilisateur_id INT UNSIGNED NOT NULL,
    nom            VARCHAR(80)  NOT NULL,
    prenom         VARCHAR(80)  NOT NULL,
    email          VARCHAR(150) NOT NULL,
    telephone      VARCHAR(20)  NOT NULL,
    adresse        VARCHAR(255) NULL,
    numero_permis  VARCHAR(30)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_clients_utilisateur UNIQUE (utilisateur_id),
    CONSTRAINT uq_clients_email UNIQUE (email),
    CONSTRAINT uq_clients_permis UNIQUE (numero_permis),
    CONSTRAINT fk_clients_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateurs (id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- vehicules
-- statut : DISPONIBLE | EN_MAINTENANCE | HORS_SERVICE
-- (la disponibilité réelle sur une période se calcule avec les locations)
-- ---------------------------------------------------------------------
CREATE TABLE vehicules (
    id              INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    categorie_id    INT UNSIGNED  NOT NULL,
    marque          VARCHAR(60)   NOT NULL,
    modele          VARCHAR(60)   NOT NULL,
    immatriculation VARCHAR(20)   NOT NULL,
    prix_journalier DECIMAL(10,2) NOT NULL,
    description     VARCHAR(500)  NULL,
    photo           VARCHAR(255)  NOT NULL DEFAULT 'images/vehicules/default.svg',
    statut          VARCHAR(20)   NOT NULL DEFAULT 'DISPONIBLE',
    PRIMARY KEY (id),
    CONSTRAINT uq_vehicules_immatriculation UNIQUE (immatriculation),
    CONSTRAINT chk_vehicules_prix CHECK (prix_journalier > 0),
    CONSTRAINT chk_vehicules_statut CHECK (statut IN ('DISPONIBLE', 'EN_MAINTENANCE', 'HORS_SERVICE')),
    CONSTRAINT fk_vehicules_categorie FOREIGN KEY (categorie_id)
        REFERENCES categories (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_vehicules_marque_modele (marque, modele),
    INDEX idx_vehicules_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- locations
-- Période occupée = [date_debut, date_fin[ (le jour de retour est libre)
-- statut : EN_ATTENTE | CONFIRMEE | TERMINEE | ANNULEE
-- Conflit si : nouveau.debut < existant.fin ET nouveau.fin > existant.debut
-- (hors locations ANNULEE)
-- ---------------------------------------------------------------------
CREATE TABLE locations (
    id            INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    client_id     INT UNSIGNED  NOT NULL,
    vehicule_id   INT UNSIGNED  NOT NULL,
    date_debut    DATE          NOT NULL,
    date_fin      DATE          NOT NULL,
    prix_total    DECIMAL(10,2) NOT NULL,
    statut        VARCHAR(20)   NOT NULL DEFAULT 'EN_ATTENTE',
    date_creation DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_locations_dates CHECK (date_fin > date_debut),
    CONSTRAINT chk_locations_prix CHECK (prix_total >= 0),
    CONSTRAINT chk_locations_statut CHECK (statut IN ('EN_ATTENTE', 'CONFIRMEE', 'TERMINEE', 'ANNULEE')),
    CONSTRAINT fk_locations_client FOREIGN KEY (client_id)
        REFERENCES clients (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_locations_vehicule FOREIGN KEY (vehicule_id)
        REFERENCES vehicules (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_locations_vehicule_periode (vehicule_id, date_debut, date_fin),
    INDEX idx_locations_client (client_id),
    INDEX idx_locations_statut (statut),
    INDEX idx_locations_date_creation (date_creation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- paiements : simple enregistrement comptable
-- (aucune donnée de carte bancaire, aucune transaction réelle)
-- moyen  : ESPECES | VIREMENT | CARTE_AGENCE
-- statut : EN_ATTENTE | VALIDE | REFUSE | REMBOURSE
-- ---------------------------------------------------------------------
CREATE TABLE paiements (
    id            INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    location_id   INT UNSIGNED  NOT NULL,
    montant       DECIMAL(10,2) NOT NULL,
    date_paiement DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    moyen         VARCHAR(20)   NOT NULL,
    statut        VARCHAR(20)   NOT NULL DEFAULT 'EN_ATTENTE',
    PRIMARY KEY (id),
    CONSTRAINT chk_paiements_montant CHECK (montant > 0),
    CONSTRAINT chk_paiements_moyen CHECK (moyen IN ('ESPECES', 'VIREMENT', 'CARTE_AGENCE')),
    CONSTRAINT chk_paiements_statut CHECK (statut IN ('EN_ATTENTE', 'VALIDE', 'REFUSE', 'REMBOURSE')),
    CONSTRAINT fk_paiements_location FOREIGN KEY (location_id)
        REFERENCES locations (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_paiements_location (location_id),
    INDEX idx_paiements_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Recommandé : utilisateur MySQL dédié (moindre privilège), à utiliser
-- dans context.xml. Décommente et remplace le mot de passe.
-- ---------------------------------------------------------------------
-- CREATE USER 'rentflow_app'@'localhost' IDENTIFIED BY 'A_PERSONNALISER';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON rentflow.* TO 'rentflow_app'@'localhost';
-- FLUSH PRIVILEGES;