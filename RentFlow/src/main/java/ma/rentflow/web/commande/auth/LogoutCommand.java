package ma.rentflow.web.commande.auth;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.Vue;

// POST /app/logout : détruit la session côté serveur
public class LogoutCommand implements Command {

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        // Une modification d'état passe toujours par POST
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        // Empêcher la mise en cache de la page
        response.setHeader("Cache-Control",
                "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Redirection : un rafraîchissement ne renvoie pas la déconnexion
        Vue.rediriger(request, response, "/app/login");
    }
}
