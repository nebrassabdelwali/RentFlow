package ma.rentflow.web.commande.client;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.Vue;

// GET /app/espace-client : espace personnel d'un CLIENT, qui ne voit que sa fiche
public class ClientSpaceCommand implements Command {

    private final ClientService clientService = new ClientService();

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        Utilisateur utilisateur = ControleAccesUtil.exigerRole(
                request, response, Role.CLIENT);

        if (utilisateur == null) {
            return;
        }

        // L'identifiant vient de la session, jamais d'un paramètre de l'URL
        Long clientId = utilisateur.getClientId();

        try {
            request.setAttribute("client", clientId == null
                    ? null
                    : clientService.trouverParId(clientId));

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données.", e);
        }

        Vue.afficher(request, response,
                "/WEB-INF/vues/clients/espace.jsp");
    }
}
