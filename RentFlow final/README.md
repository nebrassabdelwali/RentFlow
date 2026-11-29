# RentFlow — Projet Eclipse final

Application web académique de gestion de location de véhicules, destinée à l'EST Khénifra, filière Ingénierie Logicielle et Réseaux (ILR), Semestre 3.

> Cette livraison conserve l'architecture et les fonctionnalités présentes dans l'archive reçue. Les contrôles statiques effectués sont détaillés dans `rapport/Verification_Technique.md`. Les tests d'intégration qui nécessitent Tomcat et MySQL restent à exécuter sur le poste de démonstration.

## Technologies

- Java 17
- Jakarta Servlet 6.0 / JSP
- JSTL 3.0
- JDBC et `PreparedStatement`
- MySQL 8 / InnoDB
- Apache Tomcat 10.1
- Eclipse IDE for Enterprise Java and Web Developers
- HTML5, CSS3 et JavaScript

Aucun Maven, Gradle, Spring, Hibernate, JPA, JSF ou Struts n'est utilisé.

## Architecture

Le projet suit une architecture MVC multicouche :

1. **FrontServlet** (`/app/*`) : point d'entrée HTTP unique.
2. **AuthFilter** et filtres de sécurité : session, rôles, CSRF et en-têtes HTTP.
3. **Command** : une commande par action HTTP, sélectionnée par `CommandFactory`.
4. **Service** : validations métier, règles de réservation et transactions.
5. **DAO** : accès MySQL via JDBC et requêtes préparées.
6. **Modèle** : entités et énumérations.
7. **JSP/JSTL** : vues protégées sous `WEB-INF/vues`.

## Schéma de fonctionnement

```mermaid
flowchart TD
  A[Client / Administrateur] --> B[FrontServlet /app/*]
  B --> C[AuthFilter + CSRF]
  C --> D[CommandFactory]
  D --> E[Command]
  E --> F[Service métier]
  F --> G[DAO JDBC]
  G --> H[(MySQL)]
  E --> I[JSP / HTML / CSS / JS]
  I --> A
```

## Fonctionnalités présentes dans le code

### Espace ADMIN
- Tableau de bord et statistiques.
- Gestion des véhicules : liste, recherche, filtres, ajout, modification et suppression logique si un historique de location existe.
- Gestion des catégories.
- Gestion des clients.
- Gestion des locations.
- Consultation et enregistrement comptable des paiements.

### Espace CLIENT
- Tableau de bord personnel.
- Catalogue des véhicules disponibles.
- Recherche et filtres.
- Demande de réservation.
- Consultation et annulation des locations selon les règles métier.
- Consultation des paiements associés à ses propres locations.
- Consultation et mise à jour du profil.

### Règles métier importantes
- La date de fin doit être postérieure à la date de début.
- Une période est représentée par `[dateDébut, dateFin[` : le jour de retour est libre.
- Les locations non annulées ne doivent pas se chevaucher pour un même véhicule.
- La réservation est protégée par transaction et verrouillage de la ligne véhicule (`SELECT ... FOR UPDATE`).
- Les paiements sont des écritures comptables pédagogiques : aucune passerelle bancaire ni transaction carte réelle n'est intégrée.

## Structure principale

```text
RentFlow_Final/
├── .project
├── .classpath
├── .settings/
├── src/main/java/ma/rentflow/
│   ├── configuration/
│   ├── dao/
│   ├── exception/
│   ├── modele/
│   ├── service/
│   ├── util/
│   └── web/
├── src/main/webapp/
│   ├── META-INF/context.xml.example
│   ├── WEB-INF/web.xml
│   ├── WEB-INF/lib/
│   ├── WEB-INF/vues/
│   ├── css/
│   ├── images/
│   └── js/
├── database/
│   ├── schema.sql
│   ├── data.sql
│   └── INSTALLATION_MYSQL.md
└── rapport/
```


## Extensions RentFlow PRO

Les modules complémentaires sont livrés sans supprimer les tables existantes. Après avoir sauvegardé votre base, exécuter **une seule fois** :

```sql
SOURCE database/migrations/001_chat_contracts_notifications.sql;
SOURCE database/migrations/002_vehicle_photos_and_demo_cars.sql;
```

Ou lancer depuis PowerShell, à la racine du projet :

```powershell
.\database\apply_migration.ps1
```

Le script demande le mot de passe MySQL et s’arrête si la commande échoue.

Fonctionnalités ajoutées dans cette version :
- Tableau de bord agence repensé, responsive, avec indicateurs quotidiens, revenus du jour et graphique natif des revenus mensuels (sans CDN externe).
- Résumé quotidien publié automatiquement à 08:00 (fuseau `Africa/Casablanca`) dans les notifications des administrateurs. Le serveur Tomcat doit rester démarré et la migration doit avoir été appliquée.
- Messagerie interne ADMIN/CLIENT, stockée en base, avec notification au destinataire. Si les tables ne sont pas créées, la page Chat affiche une explication au lieu d'une erreur 500.
- Contrat de location imprimable depuis l'espace admin ou client ; choisir « Imprimer / Enregistrer en PDF » dans le navigateur pour obtenir le PDF.
- Signature électronique par le client connecté, avec consentement et horodatage en base. Elle est liée à la session du compte ; ce n'est pas encore une signature qualifiée juridiquement ni un lien anonyme envoyé par SMS.
- Centre de notifications et suivi des événements de réservation, messages et résumé quotidien.
- Le catalogue client existant reste le point de sélection des véhicules ; les demandes sont toujours validées côté serveur par les règles de disponibilité et de chevauchement. La migration 002 ajoute six véhicules de démonstration et des visuels SVG locaux pour les 20 véhicules du catalogue de démonstration.

**À savoir :** l'envoi externe de SMS/e-mails/WhatsApp n'est pas configuré dans cette livraison (il nécessite des identifiants d'un fournisseur). La génération du contrat PDF utilise la fonction d'impression du navigateur afin de ne pas ajouter une dépendance PDF externe.

## Prérequis

- JDK 17
- Eclipse IDE for Enterprise Java and Web Developers
- Apache Tomcat 10.1 configuré dans Eclipse
- MySQL Server 8
- MySQL Connector/J et JSTL sont déjà fournis dans `src/main/webapp/WEB-INF/lib/`.

Tomcat 10.1 fournit l'API Servlet/JSP. Ne pas ajouter un ancien `javax.servlet-api` ni embarquer une API Servlet concurrente dans `WEB-INF/lib`.

## Installation MySQL

Ouvrir un terminal dans le dossier du projet puis exécuter, dans cet ordre :

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/data.sql
```

Après `schema.sql` et `data.sql`, appliquer les migrations additives `001` à `005` avec `database/apply_migration.ps1`. Le script est conçu pour être relancé : la migration 003 contrôle les colonnes existantes, 004 associe les photos distantes de deux modèles et 005 garantit une facture unique par location.

**Attention :** `schema.sql` supprime et recrée les tables de RentFlow. Sauvegarder toute base existante avant de l'exécuter. Sur une base déjà utilisée, ne pas relancer `schema.sql` : appliquer uniquement la migration additive.

Créer ensuite un utilisateur MySQL dédié (voir `database/INSTALLATION_MYSQL.md`) et lui accorder uniquement les droits nécessaires sur `rentflow.*`. Ne pas utiliser `root` depuis l'application.

## Configuration de la connexion JDBC

1. Copier `src/main/webapp/META-INF/context.xml.example`.
2. Renommer la copie en `context.xml` dans le même dossier.
3. Remplacer `REMPLACER_PAR_UN_SECRET_FORT` par le mot de passe du compte `rentflow_app`.
4. Vérifier `username`, l'URL MySQL et le port.
5. Ne jamais publier ni committer ce fichier local : il est ignoré par `.gitignore`.

La ressource JNDI attendue par le code est `java:comp/env/jdbc/RentFlowDB`. Le nom est déclaré dans `WEB-INF/web.xml`.

Si Eclipse/Tomcat n'actualise pas le contexte après création du fichier :
- arrêter Tomcat ;
- faire `Project > Clean` ;
- faire `Clean` sur le serveur dans l'onglet Servers ;
- vérifier que `META-INF/context.xml` est présent dans le déploiement `wtpwebapps/RentFlow/META-INF/` ;
- redémarrer le serveur.

## Importer dans Eclipse

1. Décompresser `RentFlow_Final.zip`.
2. Ouvrir Eclipse.
3. Choisir **File > Import > General > Existing Projects into Workspace**.
4. Sélectionner le dossier `RentFlow_Final` (pas le dossier `src`).
5. Cocher le projet `RentFlow`, puis terminer.
6. Dans **Properties > Project Facets**, vérifier Java 17 et Dynamic Web Module 6.0.
7. Dans **Targeted Runtimes**, sélectionner Apache Tomcat 10.1.
8. Vérifier que les bibliothèques de `WEB-INF/lib` sont incluses dans le Build Path et le Deployment Assembly. Le projet contient déjà les fichiers Eclipse `.project`, `.classpath` et `.settings`.
9. Créer/configurer le `context.xml` local comme expliqué plus haut.
10. Démarrer MySQL, puis lancer le projet avec **Run As > Run on Server**.

URL locale habituelle : `http://localhost:8080/RentFlow/`

## Comptes de démonstration des scripts fournis

| Rôle | Email | Mot de passe |
|---|---|---|
| ADMIN | `admin@rentflow.ma` | `Admin@2026` |
| CLIENT | `client@rentflow.ma` | `Client@2026` |

Ces identifiants sont des comptes de démonstration issus de `data.sql`. Ils ne doivent pas être réutilisés en production. Si vous utilisez une base locale déjà existante, elle peut contenir des mots de passe différents de ceux des scripts.

## Dépannage

| Symptôme | Vérification |
|---|---|
| `NameNotFoundException: jdbc/RentFlowDB` | Vérifier que `context.xml` existe et qu'il est effectivement déployé par Tomcat. |
| `Cannot create JDBC driver` ou URL `null` | Vérifier les attributs `driverClassName`, `url`, `username` et `password` du Resource JNDI. |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Vérifier le JAR MySQL Connector/J dans `WEB-INF/lib` et le déploiement. |
| Erreur d'accès MySQL | Vérifier le compte `rentflow_app`, son mot de passe, les droits et que MySQL écoute sur le port configuré. |
| HTTP 403 | Vérifier le rôle ADMIN/CLIENT et le jeton `_csrf` pour les formulaires POST. |
| HTTP 404 | Vérifier le contexte `/RentFlow` et la route `/app/...`. |
| HTTP 500 | Consulter la console Eclipse / les logs Tomcat : la JSP d'erreur ne remplace pas l'analyse de la stack trace. |

## Limites connues et transparence

- Le téléversement de fichiers photo n'est pas intégré : le formulaire accepte un chemin d'image relatif validé. Des illustrations SVG locales sont fournies pour les véhicules de démonstration (visuels vectoriels hors ligne, non des photographies), avec image de repli en cas de chemin invalide.
- Le paiement est un enregistrement comptable de démonstration ; aucune transaction bancaire réelle n'est effectuée.
- Le contrôle anti-tentatives de connexion est en mémoire JVM.
- Le rendu JSP dans Jasper, le démarrage Tomcat, la connexion MySQL et les scénarios HTTP doivent être testés sur l'environnement de soutenance.
- L'archive reçue ne contenait pas quatre projets/dépôts séparés ni les noms des quatre membres. Le bilan d'intégration précise ce qui a pu être vérifié et ce qui reste à fournir.

## Configuration locale de démonstration

Le dossier contient désormais `src/main/webapp/META-INF/context.xml` configuré avec `root / 0000`, comme demandé pour l'environnement local. Cette configuration est volontairement réservée à une machine de démonstration. Ne jamais la déployer sur Internet. Si ton compte MySQL local n'est pas `root` avec le mot de passe `0000`, la connexion échouera.

## Migration 003 — socle des fonctions commerciales

Le script `database/migrations/003_business_features_foundation.sql` ajoute les structures de données pour les factures et leurs séquences, la liste d'attente, les demandes de prolongation, les métadonnées du permis, la caution et les taux de change MAD/EUR/USD. Les taux initiaux sont indicatifs et doivent être actualisés avant un usage commercial.

Cette migration est additive mais ses `ALTER TABLE` doivent être exécutés une seule fois sur une base existante. Sauvegarde la base avant de lancer `database/apply_migration.ps1`. Le schéma de données seul ne signifie pas que les écrans et les workflows de ces fonctions sont entièrement intégrés : consulter `rapport/ETAT_FONCTIONS_AVANCEES.md`.

## Fonctions commerciales PRO ajoutées

Les routes avancées sont accessibles depuis les menus client/admin : factures PDF (`RF-AAAA-0001`), liste d'attente avec notification interne à l'annulation, demandes de prolongation avec contrôle de conflit, vérification manuelle du permis, suivi des cautions et affichage des tarifs MAD/EUR/USD. Voir `rapport/ETAT_FONCTIONS_AVANCEES.md` pour les limites et validations effectuées.

Exécuter les migrations additives `001` à `005` une seule fois sur une base existante, après sauvegarde. La migration `003` contrôle les colonnes déjà présentes et peut être relancée. `004` référence deux photos Wikimedia Commons ; crédits et licences dans `database/IMAGE_CREDITS.md`.


### Configuration locale de démonstration

Le fichier `src/main/webapp/META-INF/context.xml` livré utilise `root` / `0000` pour MySQL local, comme demandé. Ce compte doit rester réservé à la démonstration locale ; ne pas exposer ce mot de passe sur un serveur accessible depuis Internet.


### Photos locales
La migration `006_local_vehicle_photos.sql` associe des visuels photoréalistes locaux aux véhicules compatibles. Les fichiers sont intégrés dans `src/main/webapp/images/vehicules/photos/` et ne nécessitent pas de connexion Internet. Ces visuels sont générés pour la démonstration et ne doivent pas être présentés comme des photographies officielles de modèles précis.
