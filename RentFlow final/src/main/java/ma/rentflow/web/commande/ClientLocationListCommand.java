
package ma.rentflow.web.commande;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.Utilisateur;

public class ClientLocationListCommand implements Command {

    @Override
    public String execute(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Utilisateur utilisateur =
                CommandSupport.utilisateurCourant(req);

        if (utilisateur == null) {
            return "redirect:/app/login";
        }

        if (!utilisateur.isClient()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        Integer clientId = CommandSupport.clientIdCourant(req);

        if (clientId == null || clientId <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req,
                    "Profil client introuvable. Veuillez vous reconnecter."
            );

            return "redirect:/app/login";
        }

        try {
            List<Location> locations =
                    ApplicationContext.getLocationService()
                            .listerParClient(clientId);

            req.setAttribute("locations", locations);

            return "client/mes-locations";

        } catch (RuntimeException e) {

            req.getServletContext().log(
                    "Erreur lors du chargement des locations du client.",
                    e
            );

            throw e;
        }
    }
}
