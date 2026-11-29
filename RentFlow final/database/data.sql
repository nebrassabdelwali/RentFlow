-- =====================================================================
-- RentFlow - data.sql
-- Données de démonstration (à exécuter après schema.sql).
-- Mots de passe de démonstration (stockés uniquement sous forme de hash
-- PBKDF2WithHmacSHA256, 600000 itérations, sel aléatoire de 16 octets) :
--   admin@rentflow.ma   -> Admin@2026   (ADMIN)
--   client@rentflow.ma  -> Client@2026  (CLIENT)
--   les 4 autres clients -> Client@2026
-- A changer avant toute utilisation autre qu'une démonstration.
-- =====================================================================

SET NAMES utf8mb4;
USE rentflow;

-- ---------------------------------------------------------------------
-- categories
-- ---------------------------------------------------------------------
INSERT INTO categories (id, nom, description) VALUES
(1, 'Économique', 'Petites citadines à faible consommation, idéales pour la ville'),
(2, 'Compacte',   'Voitures polyvalentes pour la ville et les trajets de courte distance'),
(3, 'Berline',    'Berlines confortables pour les longs trajets'),
(4, 'SUV',        'Véhicules surélevés pour la route et les pistes, grand coffre'),
(5, 'Utilitaire', 'Véhicules de transport pour le chargement et les déménagements'),
(6, 'Luxe',       'Véhicules haut de gamme avec équipements premium');

-- ---------------------------------------------------------------------
-- utilisateurs
-- ---------------------------------------------------------------------
INSERT INTO utilisateurs (id, email, mot_de_passe_hash, role, actif, date_creation) VALUES
(1, 'admin@rentflow.ma',            'pbkdf2_sha256$600000$L040ymWNjFIb+ayf9ccw6Q==$/A0H8ocMIhnYcSBXM+cw/IhflqcdBoyF9JNSZhRQ08I=', 'ADMIN',  1, '2026-09-01 08:00:00'),
(2, 'client@rentflow.ma',           'pbkdf2_sha256$600000$LVBSQyDevZANzb0GWPyWSg==$wK/aWb8ySiObAkoUvDFYk/dSJoa5PWHRg/3oTyDANSI=', 'CLIENT', 1, '2026-09-05 10:00:00'),
(3, 'youssef.benali@example.com',   'pbkdf2_sha256$600000$aWWX8EZaHxGgGlJbV4kY5Q==$3Aj4qFXIh/TYArsO4rzUoguB2CHUZDLSyReSUpeMTWA=', 'CLIENT', 1, '2026-09-12 11:30:00'),
(4, 'salma.elidrissi@example.com',  'pbkdf2_sha256$600000$fkWR/Lti4m8fBVdI5Usp7A==$4jvOTGWd7KOVgZKy61Ddm7pcStP/cs3m4WA+u9cZJIU=', 'CLIENT', 1, '2026-09-20 15:10:00'),
(5, 'omar.tazi@example.com',        'pbkdf2_sha256$600000$OWYySri8IMBgQ+i0YF3UJg==$ZsznyswDf8F/A8G+uytMFtIG1peULLC5srL+QPCBFP0=', 'CLIENT', 1, '2026-10-02 09:45:00'),
(6, 'nadia.cherkaoui@example.com',  'pbkdf2_sha256$600000$8xzRyPetpC8hGvJGyqbZAA==$oCSeqzupBt9t/zeGtH2nFfAVRXf1jxSXFiLVRHE9dSU=', 'CLIENT', 1, '2026-10-10 14:20:00');

-- ---------------------------------------------------------------------
-- clients (le client n°1 est le compte client de démonstration)
-- ---------------------------------------------------------------------
INSERT INTO clients (id, utilisateur_id, nom, prenom, email, telephone, adresse, numero_permis) VALUES
(1, 2, 'Alaoui',    'Karim',  'client@rentflow.ma',           '0612345678', '12 Rue Hassan II, Khénifra',        'KH123456'),
(2, 3, 'Benali',    'Youssef','youssef.benali@example.com',   '0661234567', '45 Avenue Mohammed V, Rabat',       'RB234567'),
(3, 4, 'El Idrissi','Salma',  'salma.elidrissi@example.com',  '0677345678', '8 Boulevard Zerktouni, Casablanca', 'CS345678'),
(4, 5, 'Tazi',      'Omar',   'omar.tazi@example.com',        '0650456789', '23 Rue Ibn Khaldoun, Meknès',       'MK456789'),
(5, 6, 'Cherkaoui', 'Nadia',  'nadia.cherkaoui@example.com',  '0698567890', '5 Rue Al Massira, Fès',             'FS567890');

-- ---------------------------------------------------------------------
-- vehicules (prix journaliers en MAD)
-- ---------------------------------------------------------------------
INSERT INTO vehicules (id, categorie_id, marque, modele, immatriculation, prix_journalier, description, photo, statut) VALUES
(1,  1, 'Hyundai',    'i10',        '45821-A-7',  250.00,  'Citadine 5 places, boîte manuelle, essence, climatisation',                'images/vehicules/default.svg',      'DISPONIBLE'),
(2,  1, 'Dacia',      'Sandero',    '32764-B-6',  300.00,  'Citadine économique, diesel, grand coffre, Bluetooth',                      'images/vehicules/default.svg',    'DISPONIBLE'),
(3,  1, 'Dacia',      'Logan',      '18453-D-1',  300.00,  'Berline économique 5 places, diesel, très grand coffre',                    'images/vehicules/default.svg',      'HORS_SERVICE'),
(4,  2, 'Renault',    'Clio 5',     '67219-A-5',  350.00,  'Compacte moderne, essence, écran tactile, aide au stationnement',           'images/vehicules/default.svg',     'DISPONIBLE'),
(5,  2, 'Peugeot',    '208',        '54892-H-9',  380.00,  'Compacte dynamique, diesel, i-Cockpit, régulateur de vitesse',              'images/vehicules/default.svg',      'DISPONIBLE'),
(6,  2, 'Volkswagen', 'Golf 8',     '71336-E-2',  450.00,  'Compacte premium, essence, boîte automatique, caméra de recul',             'images/vehicules/default.svg',  'EN_MAINTENANCE'),
(7,  3, 'Toyota',     'Corolla',    '29574-A-3',  500.00,  'Berline hybride, boîte automatique, très faible consommation',              'images/vehicules/default.svg',   'DISPONIBLE'),
(8,  3, 'Skoda',      'Octavia',    '83147-J-8',  520.00,  'Berline spacieuse, diesel, boîte automatique DSG, coffre de 600 litres',    'images/vehicules/default.svg',    'DISPONIBLE'),
(9,  4, 'Dacia',      'Duster',     '40962-B-4',  550.00,  'SUV 4x4 robuste, diesel, adapté aux routes de montagne',                    'images/vehicules/default.svg',     'DISPONIBLE'),
(10, 4, 'Hyundai',    'Tucson',     '56781-A-1',  700.00,  'SUV familial, diesel, boîte automatique, toit panoramique',                 'images/vehicules/default.svg',   'DISPONIBLE'),
(11, 4, 'Kia',        'Sportage',   '91623-D-6',  720.00,  'SUV confortable, diesel, boîte automatique, sièges chauffants',             'images/vehicules/default.svg',     'DISPONIBLE'),
(12, 5, 'Renault',    'Kangoo',     '37805-B-2',  450.00,  'Utilitaire 3 places, diesel, volume de chargement de 3,5 m3',               'images/vehicules/default.svg',   'DISPONIBLE'),
(13, 6, 'Mercedes',   'Classe C',   '12456-A-9',  1200.00, 'Berline de luxe, diesel, boîte automatique, intérieur cuir',                'images/vehicules/default.svg','DISPONIBLE'),
(14, 6, 'BMW',        'Série 3',    '78234-H-5',  1300.00, 'Berline sportive de luxe, diesel, boîte automatique, GPS intégré',          'images/vehicules/default.svg',      'DISPONIBLE');

-- ---------------------------------------------------------------------
-- locations
-- prix_total = DATEDIFF(date_fin, date_debut) x prix_journalier
-- Aucun chevauchement entre locations non annulées d'un même véhicule :
--   * véhicule 2 : la location 12 commence le jour où la 5 se termine (autorisé)
--   * véhicule 7 : la location 11 chevauche la 10 mais elle est ANNULEE (ignorée)
-- ---------------------------------------------------------------------
INSERT INTO locations (id, client_id, vehicule_id, date_debut, date_fin, prix_total, statut, date_creation) VALUES
(1,  1, 4,  '2026-10-05', '2026-10-08', 1050.00, 'TERMINEE',  '2026-10-01 09:00:00'),
(2,  2, 7,  '2026-10-10', '2026-10-15', 2500.00, 'TERMINEE',  '2026-10-06 11:00:00'),
(3,  3, 9,  '2026-10-20', '2026-10-27', 3850.00, 'TERMINEE',  '2026-10-15 10:00:00'),
(4,  4, 13, '2026-11-01', '2026-11-04', 3600.00, 'TERMINEE',  '2026-10-28 16:00:00'),
(5,  1, 2,  '2026-11-20', '2026-11-27', 2100.00, 'CONFIRMEE', '2026-11-18 12:00:00'),
(6,  5, 10, '2026-11-24', '2026-11-29', 3500.00, 'CONFIRMEE', '2026-11-22 09:30:00'),
(7,  2, 5,  '2026-12-01', '2026-12-05', 1520.00, 'CONFIRMEE', '2026-11-24 17:00:00'),
(8,  3, 14, '2026-12-10', '2026-12-13', 3900.00, 'EN_ATTENTE','2026-11-25 08:45:00'),
(9,  4, 12, '2026-12-15', '2026-12-20', 2250.00, 'EN_ATTENTE','2026-11-25 10:10:00'),
(10, 1, 7,  '2026-12-22', '2026-12-29', 3500.00, 'CONFIRMEE', '2026-11-23 14:00:00'),
(11, 5, 7,  '2026-12-24', '2026-12-27', 1500.00, 'ANNULEE',   '2026-11-18 13:00:00'),
(12, 2, 2,  '2026-11-27', '2026-11-30',  900.00, 'EN_ATTENTE','2026-11-25 11:30:00'),
(13, 3, 1,  '2026-11-10', '2026-11-12',  500.00, 'TERMINEE',  '2026-11-08 10:00:00'),
(14, 5, 8,  '2026-11-15', '2026-11-18', 1560.00, 'TERMINEE',  '2026-11-12 15:00:00');

-- ---------------------------------------------------------------------
-- paiements (revenus = somme des paiements VALIDE = 18 320,00 MAD)
-- ---------------------------------------------------------------------
INSERT INTO paiements (id, location_id, montant, date_paiement, moyen, statut) VALUES
(1,  1,  1050.00, '2026-10-05 10:15:00', 'CARTE_AGENCE', 'VALIDE'),
(2,  2,  2500.00, '2026-10-09 14:30:00', 'VIREMENT',     'VALIDE'),
(3,  3,  3850.00, '2026-10-20 09:00:00', 'ESPECES',      'VALIDE'),
(4,  4,  3600.00, '2026-11-01 11:45:00', 'CARTE_AGENCE', 'VALIDE'),
(5,  13,  500.00, '2026-11-10 16:20:00', 'ESPECES',      'VALIDE'),
(6,  14, 1560.00, '2026-11-15 10:00:00', 'CARTE_AGENCE', 'VALIDE'),
(7,  5,  1000.00, '2026-11-20 10:30:00', 'ESPECES',      'VALIDE'),
(8,  5,  1100.00, '2026-11-27 09:00:00', 'ESPECES',      'EN_ATTENTE'),
(9,  6,  3500.00, '2026-11-23 15:10:00', 'VIREMENT',     'VALIDE'),
(10, 7,   760.00, '2026-11-25 09:30:00', 'CARTE_AGENCE', 'VALIDE'),
(11, 11, 1500.00, '2026-11-18 13:30:00', 'VIREMENT',     'REMBOURSE');