# Architecture et diagrammes — RentFlow

## Architecture en couches

```mermaid
flowchart TD
    U[Administrateur / Client] --> B[Navigateur HTML CSS JavaScript]
    B --> F[AuthFilter et SecurityHeadersFilter]
    F --> FC[FrontServlet /app/*]
    FC --> CF[CommandFactory]
    CF --> C[Command]
    C --> S[Services métier]
    S --> D[DAO JDBC]
    D --> DS[DataSource JNDI / Tomcat Pool]
    DS --> DB[(MySQL 8 / InnoDB)]
    C --> V[JSP / JSTL dans WEB-INF/vues]
    V --> B
```

## Cas d'utilisation

```mermaid
flowchart LR
    A[Administrateur] --> A1((Gérer les véhicules))
    A --> A2((Gérer les catégories))
    A --> A3((Gérer les clients))
    A --> A4((Gérer les locations))
    A --> A5((Suivre les paiements))
    A --> A6((Consulter les statistiques))
    C[Client] --> C1((Consulter le catalogue))
    C --> C2((Rechercher un véhicule))
    C --> C3((Demander une réservation))
    C --> C4((Consulter ses locations))
    C --> C5((Annuler une réservation autorisée))
    C --> C6((Consulter ses paiements et son profil))
```

## Diagramme de classes simplifié

```mermaid
classDiagram
    class Utilisateur
    class Client
    class Categorie
    class Vehicule
    class Location
    class Paiement
    class FrontServlet
    class CommandFactory
    class Command
    class VehiculeService
    class VehiculeDAO
    Utilisateur "1" --> "0..1" Client
    Categorie "1" --> "*" Vehicule
    Client "1" --> "*" Location
    Vehicule "1" --> "*" Location
    Location "1" --> "*" Paiement
    FrontServlet --> CommandFactory
    CommandFactory --> Command
    Command --> VehiculeService
    VehiculeService --> VehiculeDAO
```

## Séquence d'une réservation

```mermaid
sequenceDiagram
    actor Client
    participant JSP as Formulaire JSP
    participant Filter as AuthFilter
    participant Command as ClientReserveCommand
    participant Service as LocationService
    participant DAO as LocationDAO / VehiculeDAO
    participant DB as MySQL InnoDB
    Client->>JSP: Saisit véhicule et dates
    JSP->>Filter: POST + session + jeton CSRF
    Filter->>Command: Vérifie rôle CLIENT et CSRF
    Command->>Service: Demande de réservation (clientId de session)
    Service->>DB: Début transaction
    Service->>DAO: Verrouille véhicule et vérifie période
    DAO->>DB: SELECT FOR UPDATE / test de chevauchement
    Service->>DB: INSERT location puis COMMIT
    Command-->>Client: Redirection vers Mes locations
```

## Modèle relationnel

- `categories(id, nom, description)` — une catégorie peut être associée à plusieurs véhicules.
- `utilisateurs(id, email, mot_de_passe_hash, role, actif, date_creation)` — compte d'accès ADMIN ou CLIENT.
- `clients(id, utilisateur_id, nom, prenom, email, telephone, adresse, numero_permis)` — fiche client liée à un utilisateur.
- `vehicules(id, categorie_id, marque, modele, immatriculation, prix_journalier, description, photo, statut)`.
- `locations(id, client_id, vehicule_id, date_debut, date_fin, prix_total, statut, date_creation)`.
- `paiements(id, location_id, montant, date_paiement, moyen, statut)`.

## Règles métier principales

- La période louée est `[dateDébut, dateFin[` : le jour de retour est libre.
- Un chevauchement existe si `nouveauDébut < existantFin` et `nouveauFin > existantDébut`.
- Les locations annulées ne bloquent pas le véhicule.
- Le véhicule doit avoir le statut administratif `DISPONIBLE`.
- Les paiements valides sont limités au montant total de la location.
- Les paiements enregistrés ne déclenchent aucun débit bancaire réel.
