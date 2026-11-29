-- RentFlow PRO - visuels photorealistes locaux inclus dans le projet.
-- Aucun appel externe : les images restent visibles hors connexion.
-- Ces images sont des visuels représentatifs générés, non des photos officielles par modèle.
USE rentflow;

UPDATE vehicules v
LEFT JOIN categories c ON c.id=v.categorie_id
SET v.photo = CASE
  WHEN LOWER(COALESCE(c.nom,'')) LIKE '%suv%'
    OR LOWER(COALESCE(c.nom,'')) LIKE '%luxe%'
    OR LOWER(v.modele) LIKE '%duster%'
    OR LOWER(v.modele) LIKE '%tucson%'
    OR LOWER(v.modele) LIKE '%sportage%'
    OR LOWER(v.modele) LIKE '%3008%'
    OR LOWER(v.modele) LIKE '%glc%'
    THEN 'images/vehicules/photos/suv-gris.webp'
  WHEN LOWER(COALESCE(c.nom,'')) LIKE '%berline%'
    OR LOWER(v.modele) LIKE '%clio%'
    OR LOWER(v.modele) LIKE '%megane%'
    OR LOWER(v.modele) LIKE '%208%'
    THEN 'images/vehicules/photos/berline-claire.webp'
  WHEN LOWER(v.marque) IN ('toyota','dacia')
    THEN 'images/vehicules/photos/berline-bleue.webp'
  ELSE 'images/vehicules/photos/berline-claire.webp'
END
WHERE v.photo IS NULL OR v.photo='' OR v.photo LIKE '%.svg'
   OR v.photo LIKE 'https://upload.wikimedia.org/%';
