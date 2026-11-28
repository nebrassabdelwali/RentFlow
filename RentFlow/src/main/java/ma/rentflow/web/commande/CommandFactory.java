package ma.rentflow.web.commande;

import ma.rentflow.web.commande.auth.DashboardCommand;
import ma.rentflow.web.commande.auth.LoginCommand;
import ma.rentflow.web.commande.auth.LogoutCommand;
import ma.rentflow.web.commande.client.ClientAddCommand;
import ma.rentflow.web.commande.client.ClientDeleteCommand;
import ma.rentflow.web.commande.client.ClientDetailsCommand;
import ma.rentflow.web.commande.client.ClientEditCommand;
import ma.rentflow.web.commande.client.ClientListCommand;
import ma.rentflow.web.commande.client.ClientSpaceCommand;
import ma.rentflow.web.commande.vehicule.VehiculeAddCommand;
import ma.rentflow.web.commande.vehicule.VehiculeDeleteCommand;
import ma.rentflow.web.commande.vehicule.VehiculeEditCommand;
import ma.rentflow.web.commande.vehicule.VehiculeListCommand;

public final class CommandFactory {

    private CommandFactory() {
    }

    public static Command getCommand(String action) {

        if (action == null || action.isBlank()) {
            return null;
        }

        switch (action) {

            // Authentification (Membre 2)
            case "login":
                return new LoginCommand();

            case "logout":
                return new LogoutCommand();

            case "admin":
                return new DashboardCommand();

            case "espace-client":
                return new ClientSpaceCommand();

            // Clients (Membre 2)
            case "clients":
                return new ClientListCommand();

            case "client-details":
                return new ClientDetailsCommand();

            case "client-ajouter":
                return new ClientAddCommand();

            case "client-modifier":
                return new ClientEditCommand();

            case "client-supprimer":
                return new ClientDeleteCommand();

            // Véhicules
            case "vehicules":
                return new VehiculeListCommand();

            case "vehicule-ajouter":
                return new VehiculeAddCommand();

            case "vehicule-modifier":
                return new VehiculeEditCommand();

            case "vehicule-supprimer":
                return new VehiculeDeleteCommand();

            default:
                return null;
        }
    }
}
