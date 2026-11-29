-- RentFlow PRO - migration additive (ne supprime aucune table ni donnée existante)
-- À exécuter une seule fois sur la base rentflow existante.
USE rentflow;

CREATE TABLE IF NOT EXISTS chat_messages (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  sender_user_id INT UNSIGNED NOT NULL,
  receiver_user_id INT UNSIGNED NOT NULL,
  location_id INT UNSIGNED NULL,
  message TEXT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  read_at DATETIME NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_chat_sender FOREIGN KEY (sender_user_id) REFERENCES utilisateurs(id) ON DELETE CASCADE,
  CONSTRAINT fk_chat_receiver FOREIGN KEY (receiver_user_id) REFERENCES utilisateurs(id) ON DELETE CASCADE,
  CONSTRAINT fk_chat_location FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE SET NULL,
  INDEX idx_chat_pair_time (sender_user_id, receiver_user_id, created_at),
  INDEX idx_chat_receiver_unread (receiver_user_id, read_at, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id INT UNSIGNED NOT NULL,
  titre VARCHAR(120) NOT NULL,
  contenu VARCHAR(500) NOT NULL,
  type VARCHAR(24) NOT NULL DEFAULT 'INFO',
  lien VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  read_at DATETIME NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES utilisateurs(id) ON DELETE CASCADE,
  INDEX idx_notifications_user_read (user_id, read_at, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS contract_signatures (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  location_id INT UNSIGNED NOT NULL,
  signed_by_user_id INT UNSIGNED NOT NULL,
  typed_name VARCHAR(160) NOT NULL,
  consent TINYINT(1) NOT NULL DEFAULT 1,
  signed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uq_contract_signature_location UNIQUE (location_id),
  CONSTRAINT fk_signature_location FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE RESTRICT,
  CONSTRAINT fk_signature_user FOREIGN KEY (signed_by_user_id) REFERENCES utilisateurs(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
