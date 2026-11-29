# Base de données RentFlow

Les deux scripts canoniques correspondent au modèle utilisé par les DAO :

- `schema.sql` : crée la base et les tables `categories`, `utilisateurs`, `clients`, `vehicules`, `locations` et `paiements`.
- `data.sql` : ajoute les données de démonstration.
- `INSTALLATION_MYSQL.md` : explique la création du compte MySQL applicatif et l'ordre d'exécution.

Exécuter `schema.sql`, puis `data.sql`, sur une base de démonstration vierge. **schema.sql est destructif** : il supprime puis recrée les tables RentFlow. Sauvegarder les données avant toute réinitialisation.

L'ancien fichier `rentflow.sql` a été écarté de la livraison : il décrivait un ancien modèle incompatible (table `reservations`, colonnes et mots de passe différents du code actuel). Ne pas l'utiliser.


## Migrations PRO

Après `schema.sql` et `data.sql` sur une base vierge, exécuter `apply_migration.ps1`. Sur une base existante, sauvegarder puis exécuter ce même script : il applique les migrations additives 001 à 005. La migration 003 est conditionnelle pour les colonnes déjà présentes ; 005 garantit l'unicité de la facture par location. Les photos distantes de 004 nécessitent Internet.


- `006_local_vehicle_photos.sql` : associe des visuels photoréalistes inclus localement aux véhicules correspondants; aucune dépendance réseau pour leur affichage.
