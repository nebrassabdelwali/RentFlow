
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class LogoutCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        // Vérification du jeton CSRF.
        if (!ma.rentflow.util.CsrfUtil.valider(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        // Invalidation complète de la session.
        HttpSession session = req.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "redirect:/app/login";
    }
}
