
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Utilisateur;

public class ClientDeleteCommand implements Command {

    @Override
    public String execute(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Utilisateur utilisateur = CommandSupport.utilisateurCourant(req);

        if (utilisateur == null) {
            return "redirect:/app/login";
        }

        if (!utilisateur.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Integer id = CommandSupport.lireEntier(req, "id");

        if (id == null || id <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req, "Identifiant client invalide.");

            return "redirect:/app/clients";
        }

        try {
            ApplicationContext.getClientService().supprimer(id);

            CommandSupport.ajouterFlashSucces(
                    req, "Le client a été supprimé avec succès.");

        } catch (BusinessException e) {
            CommandSupport.ajouterFlashErreur(
                    req, e.getMessage());
        }

        return "redirect:/app/clients";
    }
}
