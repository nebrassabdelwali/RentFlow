package ma.rentflow.web.commande.client;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Role;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.Vue;

// GET /app/clients?recherche=... : liste des clients (ADMIN)
public class ClientListCommand implements Command {

    private final ClientService clientService = new ClientService();

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        if (ControleAccesUtil.exigerRole(
                request, response, Role.ADMIN) == null) {
            return;
        }

        String motCle = request.getParameter("recherche");

        try {
            request.setAttribute("clients",
                    clientService.rechercher(motCle));

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données.", e);
        }

        request.setAttribute("recherche", motCle);

        Vue.afficher(request, response,
                "/WEB-INF/vues/clients/clients.jsp");
    }
}
