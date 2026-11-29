# Bilan d'intégration — équipe de quatre membres

## Source reçue

- Archive examinée : `RENTFLOW.zip`.
- Contenu : un seul projet Eclipse nommé `RentFlow`.
- Inventaire de la livraison corrigée : 91 fichiers source Java, 26 JSP, 10 CSS, 3 JavaScript, 2 scripts SQL canoniques et 3 JAR applicatifs.
- L'archive ne contient pas quatre archives individuelles, quatre branches identifiées, les noms des auteurs, ni un historique de commits permettant d'attribuer précisément chaque classe à un membre.

## Parties présentes dans le projet reçu

| Domaine | Éléments retrouvés |
|---|---|
| Configuration | `ApplicationContext`, `DatabaseConnection`, listener JNDI, `web.xml`, facettes Eclipse |
| Modèle | Utilisateur, Client, Catégorie, Véhicule, Location, Paiement et énumérations |
| DAO | Interfaces et implémentations JDBC des principales entités |
| Services | Services utilisateurs, clients, catégories, véhicules, locations, paiements et tableaux de bord |
| Web | FrontServlet, CommandFactory, commandes d'administration et espace client |
| Présentation | JSP admin/client/auth, fragments, CSS, JavaScript et image par défaut |
| Base de données | `schema.sql`, `data.sql` |
| Documentation | README, guide de soutenance, architecture et rapport PDF existants |

## Corrections et harmonisations réalisées

1. Correction de la propriété JSP de catégorie véhicule : `${v.nomCategorie}` ne correspondait à aucun getter du modèle ; remplacée par `${v.categorieNom}` (`getCategorieNom()`).
2. Ajout de l'immatriculation dans les critères SQL de recherche des véhicules, conformément au libellé du champ de recherche.
3. Génération des filtres de statut depuis l'énumération réelle, y compris `HORS_SERVICE`.
4. Ajout d'une miniature de véhicule dans la liste admin, avec l'image par défaut du projet.
5. Déplacement du CSS de la page d'accueil vers `css/landing.css`, car la CSP du projet interdit les styles inline.
6. Suppression du scriptlet JSP de la page d'accueil.
7. Correction du lien catalogue vers `/app/client/catalogue`, route réellement déclarée.
8. Remplacement du `context.xml` contenant des paramètres de connexion locaux par un modèle `context.xml.example` sans mot de passe personnel.
9. Correction de l'encodage XML du modèle JNDI (déclaration XML au premier caractère).
10. Suppression de `ResetAdminPassword.java`, classe temporaire contenant un mot de passe de dépannage.
11. Retrait de `database/rentflow.sql`, ancien schéma incompatible avec le modèle actuel. `schema.sql` et `data.sql` sont les scripts canoniques.
12. Suppression des `.class` générés antérieurement afin qu'Eclipse reconstruise les sources propres.
13. Ajustement de `.gitignore` pour conserver `.project`, `.classpath` et `.settings`, indispensables à l'import Eclipse.

## Contributions individuelles : éléments manquants

Aucune attribution fiable à « membre 1 », « membre 2 », « membre 3 » ou « membre 4 » n'est possible à partir de cette archive unique. Pour vérifier et intégrer les contributions distinctes, il faut fournir les ZIP, dépôts Git ou branches des autres membres, avec leurs noms et une courte indication de la fonctionnalité développée.

Aucune contribution absente n'est déclarée intégrée. Le projet livré est l'harmonisation du seul projet contenu dans l'archive reçue.
