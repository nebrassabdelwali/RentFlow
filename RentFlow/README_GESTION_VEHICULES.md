# RentFlow - Module Gestion des Vehicules

Ce dossier contient une base propre du module Vehicules, independante du FrontController de l'equipe. Il est concu pour Java 17, Eclipse Dynamic Web Project et MySQL 8.

## Contenu

- `model/Vehicule.java` : objet metier correspondant a une ligne de `vehicules`.
- `dao/VehiculeDAO.java` : interface des operations BD.
- `dao/VehiculeDAOImpl.java` : implementation JDBC (ajout, modification, suppression, liste, recherche, filtre categorie).
- `service/VehiculeService.java` et `VehiculeServiceImpl.java` : regles et validations metier.
- `util/DBConnection.java` : configuration de la connexion MySQL.
- `util/VehiculeModuleFactory.java` : point de branchement pour le futur FrontController.

Aucun Servlet/JSP de routage n'est ajoute pour le moment : le FrontController/Command de l'equipe n'est pas encore integre. Cela evite les conflits de classes lors de la fusion.

## Configuration MySQL

Par defaut, `DBConnection` utilise :

- Base : `rentflow_db`
- Serveur : `localhost:3306`
- Utilisateur : `root`
- Mot de passe : vide

Si ta configuration est differente, modifie les valeurs par defaut dans `src/main/java/ma/rentflow/util/DBConnection.java`, ou configure les proprietes Java `rentflow.db.url`, `rentflow.db.user`, `rentflow.db.password` / variables d'environnement `RENTFLOW_DB_URL`, `RENTFLOW_DB_USER`, `RENTFLOW_DB_PASSWORD`.

Le fichier `src/main/webapp/WEB-INF/lib/mysql-connector-j-9.7.0.jar` est conserve depuis le projet fourni. Dans Eclipse, s'il n'apparait pas dans le Build Path : clic droit sur le JAR > Build Path > Add to Build Path.

## Structure attendue de la table

Le DAO utilise exactement ces colonnes dans `vehicules` :

`id`, `categorie_id`, `marque`, `modele`, `immatriculation`, `prix_journalier`, `statut`, `description`, `photo`.

Le statut doit accepter `DISPONIBLE`, `LOUE`, `MAINTENANCE`. `id` est auto-increment. `immatriculation` est unique. Le DAO n'ecrit pas `date_creation` : la base lui donne sa valeur par defaut.

Avant de lancer le module, verifie la structure de la base avec `sql/verifier_table_vehicules.sql`. Le script ne supprime ni ne modifie aucune table.

## Import dans Eclipse

1. Decompresse le ZIP.
2. Dans Eclipse : `File > Import > Existing Projects into Workspace`.
3. Choisis le dossier `RentFlow` extrait.
4. Verifie `JavaSE-17`, le runtime Tomcat 10 et le JAR MySQL dans le Build Path.
5. Modifie les parametres de `DBConnection.java` si necessaire.

## Utilisation / branchement futur

Quand le FrontController sera pret, il pourra obtenir le service avec :

```java
VehiculeService service = VehiculeModuleFactory.createService();
```

Puis appeler `service.listerVehicules()`, `service.ajouterVehicule(v)`, etc. Le FrontController/Command devra convertir les parametres HTTP en objet `Vehicule` et transmettre le resultat a la JSP. Les noms et signatures des actions seront adaptes au code final de l'equipe.

Le DAO recoit une `Connection` par constructeur. La connexion doit etre geree par la couche qui la cree (par exemple, fermee a l'arret de l'application si le service est conserve dans le ServletContext). Le DAO ferme ses `PreparedStatement` et `ResultSet`, mais ne ferme pas la connexion partagee.

## Important pour la fusion

Copie les packages `ma.rentflow.model`, `ma.rentflow.dao`, `ma.rentflow.service` et `ma.rentflow.util` dans le projet principal de l'equipe. Ne remplace pas le FrontController, les autres modules ou les fichiers de configuration de l'equipe. S'il existe deja une classe `DBConnection`, comparez les deux et gardez une seule configuration commune.
