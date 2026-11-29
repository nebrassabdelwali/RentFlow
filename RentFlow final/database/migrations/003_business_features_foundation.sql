-- RentFlow PRO - socle de données pour facturation, liste d'attente,
-- prolongations, permis, caution et devises.
-- Migration additive : ne supprime aucune table ni donnée.
USE rentflow;

-- DDL conditionnel : permet de relancer le script après une interruption ou une première livraison.
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clients' AND column_name='permis_numero')=0,
 'ALTER TABLE clients ADD COLUMN permis_numero VARCHAR(60) NULL', 'SELECT 1'); PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clients' AND column_name='permis_expiration')=0,
 'ALTER TABLE clients ADD COLUMN permis_expiration DATE NULL', 'SELECT 1'); PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clients' AND column_name='permis_document_path')=0,
 'ALTER TABLE clients ADD COLUMN permis_document_path VARCHAR(255) NULL', 'SELECT 1'); PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clients' AND column_name='permis_statut')=0,
 'ALTER TABLE clients ADD COLUMN permis_statut VARCHAR(20) NOT NULL DEFAULT ''A_VERIFIER''', 'SELECT 1'); PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='locations' AND column_name='caution_montant')=0,
 'ALTER TABLE locations ADD COLUMN caution_montant DECIMAL(10,2) NOT NULL DEFAULT 0.00', 'SELECT 1'); PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='locations' AND column_name='caution_statut')=0,
 'ALTER TABLE locations ADD COLUMN caution_statut VARCHAR(20) NOT NULL DEFAULT ''NON_VERSEE''', 'SELECT 1'); PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='locations' AND column_name='devise')=0,
 'ALTER TABLE locations ADD COLUMN devise VARCHAR(3) NOT NULL DEFAULT ''MAD''', 'SELECT 1'); PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='paiements' AND column_name='devise')=0,
 'ALTER TABLE paiements ADD COLUMN devise VARCHAR(3) NOT NULL DEFAULT ''MAD''', 'SELECT 1'); PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;

CREATE TABLE IF NOT EXISTS invoice_sequences (
  annee SMALLINT NOT NULL PRIMARY KEY,
  dernier_numero INT UNSIGNED NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS factures (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  numero VARCHAR(32) NOT NULL UNIQUE,
  location_id INT UNSIGNED NOT NULL,
  client_id INT UNSIGNED NOT NULL,
  montant_ht DECIMAL(12,2) NOT NULL,
  montant_ttc DECIMAL(12,2) NOT NULL,
  devise CHAR(3) NOT NULL DEFAULT 'MAD',
  date_emission DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  statut VARCHAR(20) NOT NULL DEFAULT 'EMISE',
  fichier_pdf VARCHAR(255) NULL,
  CONSTRAINT fk_factures_location FOREIGN KEY(location_id) REFERENCES locations(id),
  CONSTRAINT fk_factures_client FOREIGN KEY(client_id) REFERENCES clients(id),
  CONSTRAINT uq_factures_location UNIQUE(location_id),
  INDEX idx_factures_client_date(client_id,date_emission)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS liste_attente (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  vehicule_id INT UNSIGNED NOT NULL,
  client_id INT UNSIGNED NOT NULL,
  date_debut DATE NOT NULL,
  date_fin DATE NOT NULL,
  statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  notifie_le DATETIME NULL,
  CONSTRAINT fk_attente_vehicule FOREIGN KEY(vehicule_id) REFERENCES vehicules(id),
  CONSTRAINT fk_attente_client FOREIGN KEY(client_id) REFERENCES clients(id),
  CONSTRAINT chk_attente_dates CHECK(date_fin > date_debut),
  INDEX idx_attente_vehicule_statut(vehicule_id,statut),
  INDEX idx_attente_client(client_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS demandes_prolongation (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  location_id INT UNSIGNED NOT NULL,
  client_id INT UNSIGNED NOT NULL,
  nouvelle_date_fin DATE NOT NULL,
  motif VARCHAR(500) NULL,
  statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
  date_demande DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  traite_le DATETIME NULL,
  CONSTRAINT fk_prolong_location FOREIGN KEY(location_id) REFERENCES locations(id),
  CONSTRAINT fk_prolong_client FOREIGN KEY(client_id) REFERENCES clients(id),
  INDEX idx_prolong_statut(statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS taux_change (
  devise CHAR(3) NOT NULL PRIMARY KEY,
  mad_pour_une_unite DECIMAL(12,6) NOT NULL,
  mis_a_jour_le DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  actif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Valeurs initiales indicatives : à actualiser avant tout affichage commercial.
INSERT INTO taux_change(devise,mad_pour_une_unite) VALUES
 ('MAD',1.000000),('EUR',10.800000),('USD',9.900000)
ON DUPLICATE KEY UPDATE devise=VALUES(devise);
