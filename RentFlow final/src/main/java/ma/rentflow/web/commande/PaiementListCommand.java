
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.interfaces.PaiementService;

/** Liste de tous les paiements pour l'administrateur. */
public class PaiementListCommand implements Command {

    private final PaiementService paiementService;

    public PaiementListCommand(PaiementService paiementService) {
        if (paiementService == null) {
            throw new IllegalArgumentException(
                    "Le service de paiement est obligatoire.");
        }

        this.paiementService = paiementService;
    }

    @Override
    public String execute(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Utilisateur utilisateur =
                CommandSupport.utilisateurCourant(req);

        if (utilisateur == null) {
            return "redirect:/app/login";
        }

        if (!utilisateur.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        if (!"GET".equalsIgnoreCase(req.getMethod())) {
            resp.setHeader("Allow", "GET");
            resp.sendError(
                    HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        req.setAttribute("paiements", paiementService.lister());
        req.setAttribute("titrePage", "Paiements");
        req.setAttribute("menuActif", "paiements");

        return "admin/paiements";
    }
}
