package ma.rentflow.web.commande.client;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Role;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.util.MetierException;
import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.Vue;

// POST /app/client-supprimer : supprime un client et son compte (ADMIN)
public class ClientDeleteCommand implements Command {

    private final ClientService clientService = new ClientService();

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        // Une suppression passe toujours par POST
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        // Vérifier le rôle ADMIN et le jeton anti-CSRF
        if (ControleAccesUtil.exigerRolePost(
                request, response, Role.ADMIN) == null) {
            return;
        }

        long id;

        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide.");
            return;
        }

        try {
            clientService.supprimerClient(id);

            request.getSession().setAttribute(
                    "messageSucces", "Client supprimé avec succès.");

        } catch (MetierException e) {

            request.getSession().setAttribute(
                    "messageErreur", e.getMessage());

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données.", e);
        }

        Vue.rediriger(request, response, "/app/clients");
    }
}
