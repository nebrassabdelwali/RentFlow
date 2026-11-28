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

// GET /app/client-ajouter : formulaire vide
// POST /app/client-ajouter : validation, création du client et de son compte
public class ClientAddCommand implements Command {

    private final ClientService clientService = new ClientService();

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        if (!"POST".equalsIgnoreCase(request.getMethod())) {

            if (ControleAccesUtil.exigerRole(
                    request, response, Role.ADMIN) != null) {

                ClientFormulaire.afficher(request, response,
                        new Client(), Collections.emptyMap(), null);
            }
            return;
        }

        // Vérifier le rôle ADMIN et le jeton anti-CSRF
        if (ControleAccesUtil.exigerRolePost(
                request, response, Role.ADMIN) == null) {
            return;
        }

        Client client = ClientFormulaire.lire(request);
        String motDePasse = request.getParameter("motDePasse");

        // Validation : un message par champ invalide
        Map<String, String> erreurs =
                clientService.valider(client, motDePasse, true);

        if (!erreurs.isEmpty()) {
            ClientFormulaire.afficher(
                    request, response, client, erreurs, null);
            return;
        }

        try {
            clientService.ajouterClient(client, motDePasse);

        } catch (MetierException e) {
            ClientFormulaire.afficher(request, response, client,
                    Collections.emptyMap(), e.getMessage());
            return;

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données.", e);
        }

        request.getSession().setAttribute(
                "messageSucces", "Client ajouté avec succès.");

        Vue.rediriger(request, response, "/app/clients");
    }
}
