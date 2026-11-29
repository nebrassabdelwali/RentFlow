# Correctifs RentFlow PRO — 27/11/2026

## Changements réalisés

- Messagerie : page accessible via `/app/admin/chat` et `/app/client/chat`, diagnostic visible si les tables SQL ne sont pas encore créées, notification non bloquante si le module de notifications rencontre une erreur, actualisation des messages toutes les cinq secondes.
- Base : script PowerShell exécute les deux migrations additives 001 et 002 ; aucune instruction DROP, TRUNCATE ou DELETE dans les migrations.
- Véhicules : 20 illustrations SVG locales hors ligne, image de secours, aperçu dans le formulaire, mise à jour des photos seulement si la photo actuelle est vide ou correspond à l'image par défaut, ajout idempotent de six véhicules de démonstration.
- Tableau de bord : graphique natif des revenus mensuels, sans bibliothèque distante, en plus des indicateurs quotidiens.
- Interface : thème clair/sombre mémorisé dans le navigateur, transitions et animations discrètes, styles responsive, tables et formulaires modernisés, navigation Chat/Notifications visible.
- JavaScript commun : activation de app.js, confirmation.js et validation.js dans les pages qui utilisent les fragments ou sont autonomes.
- Documentation : diagramme Mermaid de l'architecture et procédure de migration mises à jour.

## Vérifications effectuées

- Compilation `javac` des fichiers Java modifiés (DashboardStats, DashboardDAOImpl, ChatCommand, DashboardCommand) avec les dépendances servlet représentées par des interfaces de compilation : OK.
- Vérification syntaxique Node.js de `app.js` et des scripts inline du Dashboard et du Chat : OK.
- Parsing XML des 21 fichiers SVG : OK.
- Vérification des chemins d'images référencés par la migration : OK.
- Vérification ZIP / CRC : à refaire sur l'archive finale.

## À tester sur le poste Eclipse/Tomcat/MySQL

L'environnement de démonstration n'est pas accessible depuis cet espace : le démarrage réel de Tomcat, la connexion à votre MySQL, le rendu Jasper des JSP et les scénarios de navigation/POST restent à valider sur votre machine. Avant les migrations, faire une sauvegarde MySQL. Sur une base existante, ne jamais relancer `database/schema.sql` ; lancer uniquement `database/apply_migration.ps1`.

Les images fournies sont des illustrations vectorielles SVG locales, pas des photographies. Le téléversement de photos personnelles n'est pas ajouté dans cette correction.
