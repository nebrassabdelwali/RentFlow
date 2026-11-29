
package ma.rentflow.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.CommandFactory;

public class FrontServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VUES = "/WEB-INF/vues/";

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request,
                                HttpServletResponse response)
            throws ServletException, IOException {

        response.setCharacterEncoding("UTF-8");

        String action = request.getPathInfo();

        if (action == null || action.equals("/")) {
            action = "/login";
        }

        action = action.substring(1);

        Command command = CommandFactory.getCommand(action);

        if (command == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            String resultat = command.execute(request, response);

            // La commande a directement traité la réponse.
            if (resultat == null || resultat.isBlank()
                    || response.isCommitted()) {
                return;
            }

            // Redirection HTTP.
            if (resultat.startsWith("redirect:")) {

                String destination = resultat.substring("redirect:".length());

                if (!destination.startsWith("/")) {
                    throw new ServletException("Destination de redirection invalide.");
                }

                String url = request.getContextPath() + destination;

                response.sendRedirect(
                    response.encodeRedirectURL(url)
                );

                return;
            }

            // Forward vers une page JSP protégée.
            if (resultat.contains("..") || resultat.startsWith("/")) {
                throw new ServletException("Chemin de vue invalide.");
            }

            request.getRequestDispatcher(
                VUES + resultat + ".jsp"
            ).forward(request, response);

        } catch (Exception e) {

            getServletContext().log(
                "Erreur pendant l'exécution de la commande : " + action,
                e
            );

            if (!response.isCommitted()) {
                response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                );
            }
        }
    }
}
