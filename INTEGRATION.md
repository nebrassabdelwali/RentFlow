# RentFlow — Intégration du module 2 (clients et authentification) dans master

Le projet complet (master de l'équipe + ce module) compile. Il a été exécuté de bout en bout avec le vrai `FrontServlet` et `CommandFactory` de l'équipe sur une vraie base MySQL/MariaDB : **39 vérifications sur 39** (connexion, rôles, CSRF, CRUD, déconnexion) + **22 sur 22** sur les services. Les JSP n'ont pas été affichées dans Tomcat : suivre le scénario du §6.

## 1. Pourquoi l'ancien dépôt ne se fusionnait pas
Votre branche `feature/authentification-clients` et `master` n'ont aucun commit en commun (historiques séparés), et le projet de l'équipe est dans le dossier `RentFlow/` alors que le vôtre était à la racine. De plus l'équipe utilise `Command.execute(...)` (void) et `CommandFactory`, avec des URL `/app/<action>`. **On ne fusionne donc pas l'ancienne branche** : on part de `master` et on y ajoute ce module, adapté à leurs conventions. Votre branche reste intacte comme sauvegarde.

## 2. Git, étape par étape (Windows, invite de commandes)
Ne travaillez PAS dans le dossier actuel (il contient l'ancien projet + des fichiers non suivis). Repartez d'un clone propre :

```
cd C:\Users\windows10\Desktop
git clone https://github.com/nebrassabdelwali/RentFlow.git RentFlow-integration
cd RentFlow-integration
git switch -c integration-v2
```
1. Décompresser `RentFlow_Integration_Module2.zip` **dans** `RentFlow-integration` (le dossier `RentFlow` du zip fusionne avec celui du dépôt : accepter « remplacer » pour `CommandFactory.java` et `web.xml` seulement).
2. `git status` : vous devez voir uniquement des fichiers de ce module (voir §3). Rien d'autre.
3. Ajouter explicitement (jamais `git add .`) :
```
git add RentFlow/src RentFlow/sql
git commit -m "Ajoute le module clients et authentification (login, roles, CRUD clients)"
git push -u origin integration-v2
```
4. Sur GitHub : « Compare & pull request » de `integration-v2` vers `master`. Un autre membre relit avant de fusionner.
Ne faites jamais `git push --force`, `git reset --hard` ni `--allow-unrelated-histories`.

## 3. Fichiers du module
**Nouveaux** (aucun nom ne collisionne avec ceux de l'équipe) : `configuration/ConnexionBD`, `modele/{Client,Role,Utilisateur}`, `dao/{Client,Utilisateur}DAO(+Impl)`, `service/{Client,Utilisateur,Dashboard}Service`, `util/{ControleAccesUtil,Transaction,MotDePasseUtil,MetierException}`, `web/commande/Vue`, `web/commande/auth/{Login,Logout,Dashboard}Command`, `web/commande/client/Client{List,Details,Add,Edit,Delete,Space}Command` + `ClientFormulaire`, JSP `vues/auth/{login,admin}`, `vues/clients/{clients,client-form,client-details,espace}`, `vues/erreur.jsp`, `index.jsp`, `sql/module_clients.sql`.
**Fichiers communs modifiés (à annoncer au groupe)** :
- `CommandFactory.java` : ajout de 9 actions (`login`, `logout`, `admin`, `espace-client`, `clients`, `client-details`, `client-ajouter`, `client-modifier`, `client-supprimer`). Vos 4 actions Véhicules sont conservées telles quelles.
- `web.xml` : ajout du fichier d'accueil et des pages d'erreur 403/404/500.
**Non touchés** : `FrontServlet`, `DBConnection`, tout le module Véhicules et Locations.

URL du module : `/rentflow/app/login` (aussi `/rentflow/` et `/rentflow/app`), puis `/app/admin`, `/app/espace-client`, `/app/clients`…

## 4. Mise en route
1. **Base de données** : `ConnexionBD` réutilise `DBConnection` de l'équipe (aujourd'hui base `rentflow_test`). Dans cette base, exécuter `sql/module_clients.sql`. Il crée `clients` et `utilisateurs` (au pluriel, comme `vehicules` et `locations`) avec les colonnes que lit déjà `ClientLookupDAOImpl` du module Locations (vérifié : `findAll` et `findById` fonctionnent). Si une table `clients` existe déjà avec d'autres colonnes, la corriger d'abord.
2. **JSTL** : les JSP de l'équipe et les miennes utilisent `jakarta.tags.core`. Il faut les 2 jars JSTL 3.0 dans `RentFlow/src/main/webapp/WEB-INF/lib` : `jakarta.servlet.jsp.jstl-api-3.0.0.jar` et `jakarta.servlet.jsp.jstl-3.0.0.jar` (Maven Central). Les jars « taglibs-standard-…-migrated » de votre ancien projet utilisent les anciennes URI : ne pas les mélanger. Erreur typique si les jars manquent : « The absolute uri: [jakarta.tags.core] cannot be resolved ».
3. Eclipse : File > Import > Existing Projects into Workspace > dossier `RentFlow-integration\RentFlow`, puis Project > Clean, et lancer sur Tomcat 10.

## 5. Comptes de démonstration
| Rôle | Email | Mot de passe |
|---|---|---|
| ADMIN | admin@rentflow.ma | Admin@2026 |
| CLIENT | sara.alami@gmail.com | Client@2026 |
| CLIENT | youssef.bennani@gmail.com | Client@2026 |

## 6. Scénario de test
1. Sans connexion : `/rentflow/app/clients` → redirection vers la connexion.
2. Mauvais mot de passe, puis email inconnu → même message.
3. CLIENT → espace client (sa fiche). Ouvrir `/rentflow/app/clients` → page « Accès refusé ».
4. Déconnexion, bouton « Retour » du navigateur → la page privée n'est pas réaffichée.
5. ADMIN → tableau de bord → clients : recherche, ajout (champs vides = messages par champ), email déjà pris, ajout valide + message de succès, modification (mot de passe vide = inchangé), suppression avec confirmation.
6. Se connecter avec le client créé.
7. `SELECT email, mot_de_passe FROM utilisateurs;` → aucun mot de passe en clair.

## 7. À signaler à l'équipe (hors de mon module)
- **Les commandes Véhicules n'ont aucun contrôle d'accès** : un visiteur anonyme peut ajouter ou supprimer un véhicule. Première ligne de chaque `execute` à ajouter : `if (ControleAccesUtil.exigerRole(request, response, Role.ADMIN) == null) { return; }` (et `exigerRolePost` pour les POST, avec `<input type="hidden" name="csrf" value="${sessionScope.csrf}">` dans les formulaires).
- **Le module Locations n'est pas branché** : ses commandes utilisent une autre interface `ma.rentflow.command.Command` (méthode qui renvoie un String), des URL `/front?action=...` et des vues dans `WEB-INF/views` (le dossier réel est `vues`). Il faut les adapter à `CommandFactory` et `/app/<action>`.
- **Trois configurations MySQL différentes** : `DBConnection` (base `rentflow_test`, utilisateur `root`), le README Véhicules (`rentflow_db`) et le JNDI (`rentflow`, utilisateur `rentflow_app`). Le cahier des charges interdit `root` et un vrai mot de passe dans le dépôt. Le jour où l'équipe passe au DataSource JNDI, seule la méthode `ConnexionBD.getConnection()` de ce module change.
- Deux dossiers de modèle : `model` (équipe) et `modele` (ce module). Pas de conflit, mais à harmoniser si le groupe le souhaite.
- `context.xml` est vide et placé dans `WEB-INF/lib` : l'emplacement attendu est `META-INF/context.xml`.

## 8. Écarts avec le cahier des charges (honnêtement)
- `CommandFactory` utilise un `switch` : le cahier des charges parle d'une table de commandes (principe ouvert/fermé). À décider avec le groupe.
- Les services sont des classes (DAO passés par constructeur), pas interface + implémentation ; les commandes font `new ClientService()`.
- Pas de blocage après plusieurs échecs de connexion.

## 9. Message pour le responsable du dépôt
> Bonjour, j'ai ouvert une Pull Request `integration-v2` → `master` avec le module Clients et Authentification, adapté à notre `FrontServlet`, `CommandFactory` et `Command` (aucune autre classe de l'équipe modifiée, sauf `CommandFactory` et `web.xml`). Détails, scénario de test et remarques sur les autres modules dans `INTEGRATION.md` (§7 : contrôle d'accès des véhicules, branchement des locations, configuration MySQL commune). Merci de relire avant fusion.
