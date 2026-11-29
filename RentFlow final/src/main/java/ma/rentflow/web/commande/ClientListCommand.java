
package ma.rentflow.web.commande;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.util.Constantes;

public class ClientListCommand implements Command {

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

        String motCle = CommandSupport.lireTexte(req, "motCle");

        try {
            List<Client> clients =
                    ApplicationContext.getClientService().rechercher(motCle);

            req.setAttribute("clients", clients);
            req.setAttribute("motCle", motCle);

            return "admin/clients";

        } catch (RuntimeException e) {
            req.getServletContext().log(
                    "Erreur lors du chargement des clients.", e);

            req.setAttribute(
                    Constantes.SESSION_FLASH_ERREUR,
                    "Impossible de charger les clients.");

            throw e;
        }
    }
}
