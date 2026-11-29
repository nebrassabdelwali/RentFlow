package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Patron Command : une classe par route. Le FrontServlet l'exécute puis interprète le retour :
 * - "admin/dashboard"                    : forward vers /WEB-INF/vues/admin/dashboard.jsp ;
 * - "redirect:/app/admin/vehicules"      : redirection (Post/Redirect/Get), préfixée par le contextPath.
 * Une Command gère GET (affichage) et POST (traitement).
 */
public interface Command {

    String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception;
}