-- Verification uniquement : ce script ne modifie aucune donnee.
USE rentflow_db;

DESCRIBE vehicules;

SELECT id, categorie_id, marque, modele, immatriculation,
       prix_journalier, statut, description, photo, date_creation
FROM vehicules
LIMIT 5;

-- Valeurs de statut actuellement presentes dans la table.
SELECT DISTINCT statut FROM vehicules;
