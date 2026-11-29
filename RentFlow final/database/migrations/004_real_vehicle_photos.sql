-- Photographies réelles hébergées sur Wikimedia Commons. Les autres véhicules gardent leurs illustrations locales.
-- Renault Clio IV : ГП, CC BY-SA 4.0, https://commons.wikimedia.org/wiki/File:Renault-Clio.jpg
-- Dacia Duster II : ГП, CC BY-SA 4.0, https://commons.wikimedia.org/wiki/File:Dacia-Duster.jpg
USE rentflow;
UPDATE vehicules SET photo='https://upload.wikimedia.org/wikipedia/commons/1/15/Renault-Clio.jpg' WHERE marque='Renault' AND modele LIKE 'Clio%' AND (photo IS NULL OR photo='' OR photo LIKE '%clio-5.svg' OR photo LIKE '%default.svg');
UPDATE vehicules SET photo='https://upload.wikimedia.org/wikipedia/commons/3/3f/Dacia-Duster.jpg' WHERE marque='Dacia' AND modele LIKE 'Duster%' AND (photo IS NULL OR photo='' OR photo LIKE '%duster.svg' OR photo LIKE '%default.svg');
