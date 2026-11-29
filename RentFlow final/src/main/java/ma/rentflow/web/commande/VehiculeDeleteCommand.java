
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;

public class VehiculeDeleteCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        // Suppression autorisée uniquement par POST.
        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Integer id = CommandSupport.lireEntier(req, "id");

        if (id == null || id <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req, "Identifiant du véhicule invalide.");

            return "redirect:/app/vehicules";
        }

        try {
            ApplicationContext.getVehiculeService().supprimer(id);

            CommandSupport.ajouterFlashSucces(
                    req, "L'opération sur le véhicule a été effectuée avec succès.");

        } catch (BusinessException e) {

            CommandSupport.ajouterFlashErreur(req, e.getMessage());
        }

        return "redirect:/app/vehicules";
    }
}
