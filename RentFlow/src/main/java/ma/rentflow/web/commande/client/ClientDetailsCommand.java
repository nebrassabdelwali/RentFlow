package ma.rentflow.web.commande.client;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Client;
import ma.rentflow.modele.Role;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.Vue;

// GET /app/client-details?id=3 : fiche d'un client (ADMIN)
public class ClientDetailsCommand implements Command {

    private final ClientService clientService = new ClientService();

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        if (ControleAccesUtil.exigerRole(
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

        Client client;

        try {
            client = clientService.trouverParId(id);

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données.", e);
        }

        if (client == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Client introuvable.");
            return;
        }

        request.setAttribute("client", client);

        Vue.afficher(request, response,
                "/WEB-INF/vues/clients/client-details.jsp");
    }
}
