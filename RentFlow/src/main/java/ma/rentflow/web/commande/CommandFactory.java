package ma.rentflow.web.commande;

import ma.rentflow.web.commande.vehicule.VehiculeListCommand;
import ma.rentflow.web.commande.vehicule.VehiculeAddCommand;
import ma.rentflow.web.commande.vehicule.VehiculeEditCommand;
import ma.rentflow.web.commande.vehicule.VehiculeDeleteCommand;
public final class CommandFactory {

    private CommandFactory() {
    }

    public static Command getCommand(String action) {

        if (action == null || action.isBlank()) {
            return null;
        }

        switch (action) {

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