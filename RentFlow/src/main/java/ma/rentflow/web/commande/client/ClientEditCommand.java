package ma.rentflow.web.commande.client;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Client;
import ma.rentflow.modele.Role;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.util.MetierException;
import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.Vue;

// GET /app/client-modifier?id=3 : formulaire pré-rempli
// POST /app/client-modifier : validation et mise à jour
public class ClientEditCommand implements Command {

    private final ClientService clientService = new ClientService();

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        boolean post = "POST".equalsIgnoreCase(request.getMethod());

        // Vérifier le rôle ADMIN (et le jeton anti-CSRF pour un POST)
        Object autorise = post
                ? ControleAccesUtil.exigerRolePost(
                        request, response, Role.ADMIN)
                : ControleAccesUtil.exigerRole(
                        request, response, Role.ADMIN);

        if (autorise == null) {
            return;
        }

        long id;

        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant du client invalide.");
            return;
        }

        try {
            if (post) {
                enregistrer(request, response, id);
            } else {
                afficher(request, response, id);
            }

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données.", e);
        }
    }

    // GET : afficher le formulaire avec les anciennes informations
    private void afficher(HttpServletRequest request,
                          HttpServletResponse response, long id)
            throws SQLException, ServletException, IOException {

        Client client = clientService.trouverParId(id);

        if (client == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Client introuvable.");
            return;
        }

        ClientFormulaire.afficher(request, response,
                client, Collections.emptyMap(), null);
    }

    // POST : valider puis enregistrer les nouvelles informations
    private void enregistrer(HttpServletRequest request,
                             HttpServletResponse response, long id)
            throws SQLException, ServletException, IOException {

        Client client = ClientFormulaire.lire(request);
        client.setId(id);

        String nouveauMotDePasse = request.getParameter("motDePasse");

        Map<String, String> erreurs =
                clientService.valider(client, nouveauMotDePasse, false);

        if (!erreurs.isEmpty()) {
            ClientFormulaire.afficher(
                    request, response, client, erreurs, null);
            return;
        }

        try {
            clientService.modifierClient(client, nouveauMotDePasse);

        } catch (MetierException e) {
            ClientFormulaire.afficher(request, response, client,
                    Collections.emptyMap(), e.getMessage());
            return;
        }

        request.getSession().setAttribute(
                "messageSucces", "Client modifié avec succès.");

        Vue.rediriger(request, response, "/app/clients");
    }
}
