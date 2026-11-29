# Vérification technique RentFlow PRO — 27/11/2026

## Contrôles réussis dans l'environnement de préparation

- `javac` : compilation des nouvelles commandes avancées, de la génération PDF, de la liste d'attente, du planificateur de retours échus, de la validation des photos et des deux commandes d'annulation. Les API Servlet ont été représentées par des interfaces locales minimales pour ce contrôle.
- PDF : génération d'un exemple `RF-2026-0001` ; `pdfinfo` confirme PDF 1.4, 1 page A4.
- JavaScript : `node --check` réussi sur `js/app.js`.
- XML : `web.xml`, `META-INF/context.xml` et `context.xml.example` parsés sans erreur.
- SVG : toutes les illustrations et le nouveau logo parsés comme XML.
- JSP : équilibre statique des balises JSTL de contrôle dans toutes les vues.
- CSS : accolades équilibrées dans toutes les feuilles de style.
- Routage : absence de labels `switch` dupliqués ; routes avancées présentes.
- Sécurité de routage : routes client préfixées `/client/`, routes admin préfixées `/admin/`, conformément à `AuthFilter`.
- SQL : migrations vérifiées comme additives (aucun DROP/TRUNCATE/DELETE).

## Contrôles impossibles ici

Aucun serveur MySQL ni Tomcat 10.1/Jasper n'est installé dans cet environnement. Il reste donc à exécuter les migrations sur une copie de la base, démarrer l'application sur le poste cible, puis tester les parcours admin/client dans un navigateur. La compilation complète du projet contre le vrai Servlet API Tomcat et la compilation Jasper de toutes les JSP ne sont pas certifiées par les contrôles locaux ci-dessus.

Les photos Renault Clio IV et Dacia Duster II sont servies depuis Wikimedia Commons et nécessitent Internet. Les autres véhicules utilisent des illustrations SVG locales. Les taux EUR/USD sont indicatifs. Le contrôle du permis est manuel ; le téléversement sécurisé d'un scan n'est pas inclus. Le suivi de caution est comptable/interne et ne réalise aucun paiement bancaire.
