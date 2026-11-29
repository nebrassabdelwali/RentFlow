package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.Utilisateur;

/** Consultation des paiements liés exclusivement aux locations du client connecté. */
public class ClientPaiementListCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        Utilisateur utilisateur = CommandSupport.utilisateurCourant(req);
        Integer clientId = CommandSupport.clientIdCourant(req);

        if (utilisateur == null || !utilisateur.isClient()
                || clientId == null || clientId <= 0) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        req.setAttribute("paiements",
                ApplicationContext.getPaiementService().listerParClient(clientId));
        return "client/mes-paiements";
    }
}
