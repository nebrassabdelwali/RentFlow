# Installation MySQL — RentFlow

Exécuter les commandes avec un compte administrateur MySQL. Adapter le mot de passe à une valeur forte et personnelle.

```sql
CREATE DATABASE IF NOT EXISTS rentflow
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'rentflow_app'@'localhost'
  IDENTIFIED BY 'REMPLACER_PAR_UN_SECRET_FORT';

GRANT SELECT, INSERT, UPDATE, DELETE
  ON rentflow.* TO 'rentflow_app'@'localhost';

FLUSH PRIVILEGES;
```

Puis importer dans cet ordre depuis un terminal :

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/data.sql
```

Le script `schema.sql` supprime et recrée les tables : ne pas le relancer sur une base contenant des données à conserver.

Copier `src/main/webapp/META-INF/context.xml.example` vers `context.xml`, puis renseigner le compte `rentflow_app` dans `username` et `password`. Ne pas utiliser le compte `root` pour l'application et ne jamais versionner le fichier local `context.xml`.

Comptes de démonstration créés par `data.sql` :

- Administrateur : `admin@rentflow.ma` / `Admin@2026`
- Client : `client@rentflow.ma` / `Client@2026`

Ces identifiants sont exclusivement destinés à la démonstration locale. Les remplacer avant tout déploiement réel.
