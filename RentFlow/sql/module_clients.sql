-- Module 2 : clients et authentification
-- À exécuter dans la base utilisée par util/DBConnection (aujourd'hui : rentflow_test),
-- par exemple :  USE rentflow_test;  puis ce script.
--
-- Les tables sont au pluriel comme le reste de l'équipe (vehicules, locations, clients) :
-- ClientLookupDAOImpl (module Locations) lit déjà « clients(id, nom, prenom, telephone, email) ».
-- Si une table « clients » existe déjà avec d'autres colonnes, la corriger avant de lancer ce script.

CREATE TABLE IF NOT EXISTS clients (
    id               BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nom              VARCHAR(80)  NOT NULL,
    prenom           VARCHAR(80)  NOT NULL,
    email            VARCHAR(120) NOT NULL UNIQUE,
    telephone        VARCHAR(25)  NOT NULL,
    adresse          VARCHAR(255) NOT NULL,
    date_inscription TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS utilisateurs (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nom           VARCHAR(80)  NOT NULL,
    prenom        VARCHAR(80)  NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(255) NOT NULL,
    role          ENUM('ADMIN', 'CLIENT') NOT NULL DEFAULT 'CLIENT',
    client_id     BIGINT       NULL UNIQUE,
    actif         BOOLEAN      NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- supprimer un client supprime aussi son compte
    CONSTRAINT fk_utilisateurs_clients
        FOREIGN KEY (client_id) REFERENCES clients (id)
        ON DELETE CASCADE,
    -- un CLIENT est lié à un client, un ADMIN n'en a pas
    CONSTRAINT ck_utilisateurs_role CHECK (
        (role = 'CLIENT' AND client_id IS NOT NULL)
        OR (role = 'ADMIN' AND client_id IS NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Jeu d'essai
-- Comptes de démonstration :
--   ADMIN  : admin@rentflow.ma            / Admin@2026
--   CLIENT : sara.alami@gmail.com         / Client@2026
--   CLIENT : youssef.bennani@gmail.com    / Client@2026
-- Les mots de passe sont hachés (PBKDF2 + sel) : aucun mot de passe en clair.

INSERT IGNORE INTO clients (id, nom, prenom, email, telephone, adresse) VALUES
(1, 'Alami', 'Sara', 'sara.alami@gmail.com', '0661123456', '14 Avenue Hassan II, Khénifra'),
(2, 'Bennani', 'Youssef', 'youssef.bennani@gmail.com', '0662234567', '28 Quartier Administratif, Khénifra'),
(3, 'Idrissi', 'Khadija', 'khadija.idrissi@gmail.com', '0663345678', '5 Rue Al Massira, Béni Mellal'),
(4, 'Tazi', 'Omar', 'omar.tazi@gmail.com', '0664456789', '19 Boulevard Mohammed V, Meknès'),
(5, 'Chraibi', 'Salma', 'salma.chraibi@gmail.com', '0665567890', '42 Hay Riad, Rabat'),
(6, 'Mansouri', 'Hamza', 'hamza.mansouri@gmail.com', '0666678901', '7 Rue Ibn Sina, Fès'),
(7, 'Berrada', 'Imane', 'imane.berrada@gmail.com', '0667789012', '33 Avenue des FAR, Casablanca'),
(8, 'Ouazzani', 'Mehdi', 'mehdi.ouazzani@gmail.com', '0668890123', '11 Quartier Amal, Khénifra'),
(9, 'Fassi', 'Nadia', 'nadia.fassi@gmail.com', '0669901234', '22 Rue Zerktouni, Marrakech'),
(10, 'Kabbaj', 'Anas', 'anas.kabbaj@gmail.com', '0670012345', '9 Boulevard Allal Ben Abdellah, Tanger');

INSERT IGNORE INTO utilisateurs (id, nom, prenom, email, mot_de_passe, role, client_id, actif) VALUES
(1, 'Slimani', 'Admin', 'admin@rentflow.ma', 'UmVudEZsb3dTYWx0MDEhIQ==:AMfmkk3ScWLOhgdbBrXB73iHiQODkztA/mceS1ABkSA=', 'ADMIN', NULL, TRUE),
(2, 'Alami', 'Sara', 'sara.alami@gmail.com', 'UmVudEZsb3dTYWx0MDIhIQ==:tmXTq9jPdC5ZueN2gpoIAWGRyo49rutbNras6Lifrok=', 'CLIENT', 1, TRUE),
(3, 'Bennani', 'Youssef', 'youssef.bennani@gmail.com', 'UmVudEZsb3dTYWx0MDMhIQ==:bERqioyUh7G+0uq+B0JqLE6fRoywFaebHHORnibpNig=', 'CLIENT', 2, TRUE);
