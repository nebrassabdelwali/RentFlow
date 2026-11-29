# Rapport de vérification technique — RentFlow

Date de l'audit et de la livraison : 26 novembre 2026.

## 1. Périmètre

Archive reçue : `RENTFLOW.zip`, un seul projet Eclipse. Après nettoyage de la livraison : 91 sources Java, 26 JSP, 10 CSS, 3 fichiers JavaScript, 2 scripts SQL canoniques et 3 bibliothèques JAR applicatives.

## 2. Corrections effectuées

- Vue véhicules : propriété EL de catégorie alignée sur le getter `getCategorieNom()`.
- Recherche véhicules : marque, modèle, libellé combiné et immatriculation.
- Filtres véhicules : valeurs issues de l'énumération, dont `HORS_SERVICE`.
- Liste véhicules : miniature et image de remplacement.
- Page d'accueil : styles déplacés dans `css/landing.css` pour respecter la CSP `style-src 'self'`; scriptlet retiré.
- Route catalogue : lien aligné sur `/app/client/catalogue`.
- Configuration : aucun mot de passe MySQL personnel livré ; modèle JNDI avec utilisateur dédié et placeholder.
- Nettoyage : classe temporaire de réinitialisation de mot de passe, ancien SQL incompatible et anciens `.class` retirés.
- Eclipse : `.project`, `.classpath` et `.settings` conservés dans la livraison ; `.gitignore` ajusté.

## 3. Vérifications exécutées

| Contrôle | Résultat réel |
|---|---|
| Compilation propre `javac --release 17` de 53 sources Java hors paquet web et classes Servlet-dépendantes | Réussie |
| Analyse XML de `.project`, `.classpath`, fichiers de facettes/composant Eclipse, `WEB-INF/web.xml` et `context.xml.example` | Réussie |
| Vérification syntaxique des 3 fichiers JavaScript avec `node --check` | Réussie |
| Analyse statique des 26 JSP : présence de scriptlets | Aucun scriptlet détecté |
| Analyse des formulaires POST JSP | 16 formulaires détectés ; tous contiennent un champ `_csrf` |
| Routes d'application trouvées dans les vues vs `CommandFactory` | Aucune route non mappée détectée |
| Vérification PBKDF2 des comptes de démonstration | Mot de passe ADMIN vrai, mot de passe CLIENT vrai, mauvais mot de passe faux |
| Recherche de l'ancienne propriété `${v.nomCategorie}` | Remplacée par `${v.categorieNom}` |

### Limite de compilation

L'environnement d'audit ne disposait pas de l'API officielle Jakarta Servlet 6.0 / runtime Tomcat 10.1. La compilation propre a porté sur 53 sources hors paquet web et hors classes dépendant de Servlet. Les 37 sources important `jakarta.servlet`, ainsi que `CommandFactory` qui référence les commandes Servlet, n'ont pas été compilées dans cet environnement. Elles doivent être vérifiées par Eclipse contre le runtime Tomcat 10.1 du poste de démonstration.

## 4. Tests non exécutés

Aucun serveur MySQL 8 ni Tomcat 10.1 opérationnel n'était disponible pendant cet audit. Les tests suivants restent à effectuer :

- exécuter réellement `schema.sql`, puis `data.sql` dans MySQL 8 ;
- démarrer Tomcat et vérifier la DataSource JNDI ;
- laisser Jasper compiler les JSP ;
- tester la connexion ADMIN et CLIENT par HTTP ;
- tester les CRUD véhicules, catégories, clients, locations et paiements ;
- tester une réservation valide, un chevauchement refusé et deux demandes concurrentes ;
- tester CSRF, accès non autorisé, annulation et consultation des données client ;
- vérifier le rendu responsive dans un navigateur.

Aucun de ces tests d'intégration n'est déclaré réussi.

## 5. Comptes de démonstration des scripts

- ADMIN : `admin@rentflow.ma` / `Admin@2026`
- CLIENT : `client@rentflow.ma` / `Client@2026`

Les comptes sont créés par `database/data.sql`. Une base déjà utilisée sur le poste peut contenir d'autres mots de passe.

## 6. Limites fonctionnelles visibles dans les sources

- Pas de téléversement de photos : chemin relatif validé et image par défaut.
- Paiements à but comptable/pédagogique, sans passerelle bancaire.
- Protection anti-tentatives conservée en mémoire JVM.
- L'exécution réelle sous Tomcat/MySQL reste obligatoire avant de présenter le projet comme entièrement validé.
