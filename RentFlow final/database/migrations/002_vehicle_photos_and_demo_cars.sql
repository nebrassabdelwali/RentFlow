-- RentFlow PRO - photos locales et véhicules de démonstration (migration additive)
USE rentflow;

UPDATE vehicules SET photo='images/vehicules/hyundai-i10.svg' WHERE marque='Hyundai' AND modele='i10' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/dacia-sandero.svg' WHERE marque='Dacia' AND modele='Sandero' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/dacia-logan.svg' WHERE marque='Dacia' AND modele='Logan' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/renault-clio-5.svg' WHERE marque='Renault' AND modele='Clio 5' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/peugeot-208.svg' WHERE marque='Peugeot' AND modele='208' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/volkswagen-golf-8.svg' WHERE marque='Volkswagen' AND modele='Golf 8' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/toyota-corolla.svg' WHERE marque='Toyota' AND modele='Corolla' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/skoda-octavia.svg' WHERE marque='Skoda' AND modele='Octavia' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/dacia-duster.svg' WHERE marque='Dacia' AND modele='Duster' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/hyundai-tucson.svg' WHERE marque='Hyundai' AND modele='Tucson' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/kia-sportage.svg' WHERE marque='Kia' AND modele='Sportage' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/renault-kangoo.svg' WHERE marque='Renault' AND modele='Kangoo' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/mercedes-classe-c.svg' WHERE marque='Mercedes' AND modele='Classe C' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');
UPDATE vehicules SET photo='images/vehicules/bmw-serie-3.svg' WHERE marque='BMW' AND modele='Série 3' AND (photo IS NULL OR photo='' OR photo='images/vehicules/default.svg');

-- Six véhicules de démonstration supplémentaires. Chaque insertion est protégée par l'immatriculation unique.
INSERT INTO vehicules (categorie_id, marque, modele, immatriculation, prix_journalier, description, photo, statut)
SELECT c.id, 'Toyota', 'Yaris', 'RF-2026-101', 330, 'Citadine hybride, caméra de recul, climatisation', 'images/vehicules/toyota-yaris.svg', 'DISPONIBLE'
FROM categories c
WHERE c.nom='Économique' AND NOT EXISTS (SELECT 1 FROM vehicules v WHERE v.immatriculation='RF-2026-101')
LIMIT 1;
INSERT INTO vehicules (categorie_id, marque, modele, immatriculation, prix_journalier, description, photo, statut)
SELECT c.id, 'Renault', 'Mégane', 'RF-2026-102', 490, 'Berline confortable pour les trajets interurbains', 'images/vehicules/renault-megane.svg', 'DISPONIBLE'
FROM categories c
WHERE c.nom='Berline' AND NOT EXISTS (SELECT 1 FROM vehicules v WHERE v.immatriculation='RF-2026-102')
LIMIT 1;
INSERT INTO vehicules (categorie_id, marque, modele, immatriculation, prix_journalier, description, photo, statut)
SELECT c.id, 'Peugeot', '3008', 'RF-2026-103', 780, 'SUV familial avec grand coffre et aides à la conduite', 'images/vehicules/peugeot-3008.svg', 'DISPONIBLE'
FROM categories c
WHERE c.nom='SUV' AND NOT EXISTS (SELECT 1 FROM vehicules v WHERE v.immatriculation='RF-2026-103')
LIMIT 1;
INSERT INTO vehicules (categorie_id, marque, modele, immatriculation, prix_journalier, description, photo, statut)
SELECT c.id, 'Dacia', 'Jogger', 'RF-2026-104', 620, 'Véhicule familial spacieux, 7 places', 'images/vehicules/dacia-jogger.svg', 'DISPONIBLE'
FROM categories c
WHERE c.nom='SUV' AND NOT EXISTS (SELECT 1 FROM vehicules v WHERE v.immatriculation='RF-2026-104')
LIMIT 1;
INSERT INTO vehicules (categorie_id, marque, modele, immatriculation, prix_journalier, description, photo, statut)
SELECT c.id, 'Mercedes', 'GLC', 'RF-2026-105', 1450, 'SUV premium automatique, intérieur haut de gamme', 'images/vehicules/mercedes-glc.svg', 'DISPONIBLE'
FROM categories c
WHERE c.nom='Luxe' AND NOT EXISTS (SELECT 1 FROM vehicules v WHERE v.immatriculation='RF-2026-105')
LIMIT 1;
INSERT INTO vehicules (categorie_id, marque, modele, immatriculation, prix_journalier, description, photo, statut)
SELECT c.id, 'Renault', 'Express', 'RF-2026-106', 470, 'Utilitaire pratique pour transport et déménagement', 'images/vehicules/renault-express.svg', 'DISPONIBLE'
FROM categories c
WHERE c.nom='Utilitaire' AND NOT EXISTS (SELECT 1 FROM vehicules v WHERE v.immatriculation='RF-2026-106')
LIMIT 1;
