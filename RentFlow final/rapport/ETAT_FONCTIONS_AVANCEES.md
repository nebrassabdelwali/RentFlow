# RentFlow PRO — état des fonctions avancées

## Intégrations présentes dans le code source

- Factures PDF : génération à la demande, stockage du numéro en base, compteur transactionnel annuel et format `RF-AAAA-0001`. Le PDF est un document simple d'une page, pas une facture fiscale certifiée.
- Liste d'attente : inscription client pour une période occupée ; notification interne au premier client en attente après annulation d'une location par un client ou un administrateur, et traitement automatique des retours échus toutes les cinq minutes.
- Prolongation : demande client ; traitement admin avec contrôle des conflits de réservation avant mise à jour ; notification interne au client après décision.
- Permis : saisie du numéro et de l'expiration par le client ; validation/refus manuel par l'administrateur. Aucun téléversement de scan n'est activé.
- Caution : montant et statut suivis par l'administrateur (non versée, versée, restituée, retenue). Aucun encaissement bancaire n'est exécuté.
- Devises : sélecteur MAD/EUR/USD sur le catalogue ; taux initiaux indicatifs provenant de `taux_change`. Pas de flux de change temps réel.
- Identité visuelle : nouveau logo SVG, navigation enrichie, interface resserrée et styles responsive communs.
- Photos : photos Renault Clio IV et Dacia Duster II chargées depuis Wikimedia Commons (connexion Internet requise), avec crédits dans `database/IMAGE_CREDITS.md`. Les autres véhicules utilisent des illustrations SVG locales.

## Vérifications statiques effectuées

- Compilation `javac` des nouvelles commandes avancées, de l'utilitaire de liste d'attente, de `ValidationUtil` et des commandes d'annulation avec interfaces Servlet locales de test.
- Génération d'un PDF de test ; contrôle du fichier par `pdfinfo` : PDF 1.4, une page A4.
- `node --check` sur `js/app.js`.
- XML valide pour `web.xml` et `META-INF/context.xml`.
- Contrôle statique des routes ajoutées et de l'équilibre des balises JSTL dans les JSP.
- Contrôle de l'autorisation des routes client/admin via les préfixes utilisés par `AuthFilter`.

## Non vérifié sur le poste réel

L'environnement de livraison ne dispose pas de MySQL ni de Tomcat 10.1. Il n'a donc pas été possible d'exécuter les migrations, compiler les JSP avec Jasper, vérifier les connexions JNDI, ni effectuer les scénarios navigateur avec les comptes réels. Ces tests restent indispensables avant une démonstration ou une mise en production.

Les taux de change fournis sont des valeurs de démonstration. Les photos Wikimedia sont distantes et peuvent ne pas s'afficher hors connexion ; les images SVG locales servent de solution de repli.


## Correctifs navigation et interface (27/11/2026)
- Menu d’administration harmonisé dans la page Gestion des clients; accès directs aux prolongations, vérification des permis, cautions et notifications.
- La liste d’attente client affiche maintenant les véhicules de la flotte, y compris ceux actuellement indisponibles, afin de permettre une demande d’attente.
- Quatre visuels photoréalistes locaux sont fournis dans le projet et associés par la migration 006; ils restent disponibles hors ligne. Ce sont des visuels générés, pas des photographies officielles de véhicules réels.
