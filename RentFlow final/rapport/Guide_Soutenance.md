# Guide de soutenance RentFlow — 10 à 15 minutes

## Préparation avant le passage

- Démarrer MySQL 8.
- Vérifier que `rentflow` est initialisée avec `schema.sql`, puis `data.sql`.
- Vérifier le compte JNDI dans `META-INF/context.xml`.
- Démarrer Tomcat 10.1 depuis Eclipse.
- Ouvrir `http://localhost:8080/RentFlow/`.
- Garder une réservation de test et une période déjà occupée à portée de main.
- Ne pas utiliser de vraies données de carte bancaire : les paiements sont des écritures comptables de démonstration.

## Scénario de présentation (environ 13 minutes)

| Temps | Démonstration | Explication |
|---|---|---|
| 0:00–1:00 | Présenter RentFlow et le besoin | Centraliser le parc automobile, les clients, les réservations et le suivi financier. |
| 1:00–2:30 | Expliquer l'architecture | MVC, FrontServlet, Filter, Command, Service, DAO, JDBC, MySQL. |
| 2:30–5:30 | Connexion ADMIN et tableau de bord | Montrer les statistiques, puis véhicules, catégories, clients, locations et paiements. |
| 5:30–7:00 | Gérer un véhicule | Rechercher par marque/modèle/immatriculation, filtrer, ajouter ou modifier un véhicule de test. |
| 7:00–9:30 | Connexion CLIENT et catalogue | Rechercher un véhicule, afficher son prix et envoyer une demande de réservation. |
| 9:30–10:45 | Mes locations et paiements | Montrer l'historique personnel et expliquer la séparation des données par client connecté. |
| 10:45–12:00 | Règle anti-chevauchement | Essayer une période déjà occupée et expliquer la transaction, le verrou `FOR UPDATE` et la condition de chevauchement. |
| 12:00–13:15 | Sécurité et base | PBKDF2, rôles, CSRF, requêtes préparées, JNDI, clés étrangères. |
| 13:15–14:00 | Limites et conclusion | Paiements simulés/comptables, absence d'upload photo et tests d'intégration à effectuer sur le poste. |

Adapter la durée à la démonstration réelle. Ne pas annoncer comme réussi un test qui n'a pas été exécuté le jour de la soutenance.

## Explications techniques à maîtriser

- **MVC** : séparation du modèle, du traitement HTTP et des vues.
- **Servlet** : composant Java côté serveur qui reçoit les requêtes HTTP.
- **JSP/JSTL** : génération des pages HTML à partir des attributs préparés par les commandes.
- **Front Controller** : `FrontServlet` reçoit les routes `/app/*` et délègue à la commande appropriée.
- **Command** : une classe représente une action métier déclenchée par une route.
- **Service** : porte les validations et règles métier, sans dépendre de l'affichage.
- **DAO** : encapsule les requêtes SQL et transforme les lignes en objets Java.
- **JDBC** : API Java de connexion et d'exécution SQL.
- **JNDI/DataSource** : Tomcat fournit un pool de connexions référencé par `java:comp/env/jdbc/RentFlowDB`.
- **Transaction** : plusieurs opérations SQL sont validées ensemble ou annulées ensemble.
- **InnoDB / `SELECT FOR UPDATE`** : verrouille la ligne véhicule pendant le contrôle de disponibilité pour sérialiser les demandes concurrentes.
- **CSRF** : le jeton lié à la session protège les requêtes POST.
- **PBKDF2** : dérivation lente du mot de passe avec sel aléatoire, plutôt qu'un stockage en clair.
- **PreparedStatement** : sépare les valeurs utilisateur du texte SQL pour limiter l'injection SQL.

## Questions probables du professeur et réponses

1. **Pourquoi une architecture MVC ?** Pour séparer les responsabilités et faciliter la maintenance.
2. **Pourquoi un Front Controller ?** Pour centraliser le routage et les traitements transversaux.
3. **Pourquoi Command ?** Pour associer une classe à chaque action HTTP.
4. **Pourquoi Service et DAO séparés ?** Le Service applique les règles métier ; le DAO gère le SQL.
5. **Pourquoi JDBC plutôt que JPA ?** JDBC est une contrainte du projet et rend explicites les requêtes et transactions.
6. **Comment éviter l'injection SQL ?** Les valeurs sont passées via `PreparedStatement`.
7. **Comment éviter un double-booking ?** Transaction, verrouillage du véhicule, vérification des chevauchements, insertion puis commit.
8. **Quelle est la condition de chevauchement ?** `nouveauDébut < existantFin` et `nouveauFin > existantDébut`, en ignorant les locations annulées.
9. **Pourquoi le jour de retour est-il libre ?** Les périodes sont semi-ouvertes `[début, fin[`.
10. **Comment séparer ADMIN et CLIENT ?** Le filtre vérifie le rôle dans la session côté serveur.
11. **Qu'est-ce que CSRF ?** Une requête forcée depuis un autre site ; le jeton de session permet de rejeter la requête.
12. **Pourquoi hacher les mots de passe ?** Ne jamais stocker le mot de passe en clair ; PBKDF2 rend les essais coûteux.
13. **À quoi sert JNDI ?** À obtenir la DataSource gérée par Tomcat sans coder les identifiants dans les DAO.
14. **Le paiement est-il réel ?** Non. Il s'agit d'un suivi comptable pédagogique, sans passerelle bancaire.
15. **Quelles limites restent ?** Tests réels Tomcat/MySQL à effectuer, upload de photos non intégré, anti-bruteforce en mémoire et contributions des autres dépôts à récupérer.

## Répartition de parole (à personnaliser)

- Membre 1 : contexte, besoin et objectifs — `[Nom à renseigner]`.
- Membre 2 : architecture et base de données — `[Nom à renseigner]`.
- Membre 3 : espace ADMIN et gestion — `[Nom à renseigner]`.
- Membre 4 : espace CLIENT, réservations, tests et conclusion — `[Nom à renseigner]`.

Cette répartition est une proposition : l'archive ne permet pas d'identifier les contributions réelles de chaque membre.
