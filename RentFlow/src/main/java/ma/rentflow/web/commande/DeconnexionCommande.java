
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.web.Commande;

public class DeconnexionCommande implements Commande {

    @Override
    public String executer(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        // Récupérer la session existante
        HttpSession session = request.getSession(false);

        // Supprimer la session
        if (session != null) {
            session.invalidate();
        }

        // Empêcher la mise en cache de la page
        response.setHeader(
            "Cache-Control",
            "no-cache, no-store, must-revalidate"
        );

        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Retourner vers la page de connexion
        return "/WEB-INF/vues/login.jsp";
    }
}

