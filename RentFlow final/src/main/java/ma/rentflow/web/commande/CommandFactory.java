
package ma.rentflow.web.commande;

import ma.rentflow.configuration.ApplicationContext;

public final class CommandFactory {

    private CommandFactory() {
        // Classe utilitaire.
    }

    public static Command getCommand(String action) {

        if (action == null || action.isBlank()) {
            return new LoginCommand();
        }

        switch (action) {

            // =========================
            // AUTHENTIFICATION
            // =========================

            case "login":
                return new LoginCommand();

            case "logout":
                return new LogoutCommand();

            case "access-denied":
                return new AccessDeniedCommand();


            // =========================
            // TABLEAUX DE BORD
            // =========================

            case "dashboard":
                return new DashboardCommand();

            case "client/dashboard":
                return new ClientDashboardCommand();

            case "admin/chat":
            case "client/chat":
                return new ChatCommand();

            case "admin/contrat":
            case "client/contrat":
                return new ContractCommand();

            case "client/signature":
                return new ContractSignatureCommand();

            case "admin/notifications":
            case "client/notifications":
                return new NotificationCommand();

            // FONCTIONS AVANCEES RENTFLOW
            case "client/invoice/pdf":
            case "admin/invoice/pdf":
            case "client/waitlist":
            case "client/extensions":
            case "admin/extensions":
            case "client/license":
            case "admin/licenses":
            case "admin/deposits":
            case "client/currency":
                return new AdvancedFeaturesCommand(action);


            // =========================
            // VÉHICULES
            // =========================

            case "vehicules":
            case "admin/vehicules":
                return new VehiculeListCommand();

            case "vehicule-ajouter":
                return new VehiculeAddCommand();

            case "vehicule-modifier":
                return new VehiculeEditCommand();

            case "vehicule-supprimer":
                return new VehiculeDeleteCommand();

            case "client/catalogue":
                return new VehiculeCatalogCommand();


            // =========================
            // CATÉGORIES
            // =========================

            case "categories":
            case "admin/categories":
                return new CategorieListCommand();

            case "categorie-ajouter":
            case "admin/categorie-ajouter":
                return new CategorieAddCommand();

            case "categorie-modifier":
            case "admin/categorie-modifier":
                return new CategorieEditCommand();

            case "categorie-supprimer":
            case "admin/categorie-supprimer":
                return new CategorieDeleteCommand();


            // =========================
            // CLIENTS - ADMINISTRATION
            // =========================

            case "clients":
                return new ClientListCommand();

            case "client-ajouter":
                return new ClientAddCommand();

            case "client-modifier":
                return new ClientEditCommand();

            case "client-supprimer":
                return new ClientDeleteCommand();


            // =========================
            // ESPACE CLIENT
            // =========================

            case "client/profil":
                return new ClientProfileCommand();

            case "client/locations":
                return new ClientLocationListCommand();

            case "client/paiements":
                return new ClientPaiementListCommand();

            case "client/reserver":
                return new ClientReserveCommand();

            case "client/location-annuler":
                return new ClientLocationCancelCommand();


            // =========================
            // LOCATIONS - ADMINISTRATION
            // =========================

            case "locations":
                return new LocationListCommand();

            case "location-ajouter":
                return new LocationAddCommand();

            case "location-modifier":
                return new LocationEditCommand();

            case "location-annuler":
                return new LocationCancelCommand();


            // =========================
            // PAIEMENTS
            // =========================

            case "admin/paiements":
            case "paiements":
                return new PaiementListCommand(
                        ApplicationContext.getPaiementService()
                );

            case "admin/paiement-ajouter":
            case "admin/paiements/ajouter":
            case "paiement-ajouter":
                return new PaiementAddCommand(
                        ApplicationContext.getPaiementService(),
                        ApplicationContext.getLocationService()
                );


            // =========================
            // ACTION INCONNUE
            // =========================

            default:
                return null;
        }
    }
}
