
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Client;
import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.Commande;

public class VoirClientCommande implements Commande {

    private final ClientService clientService = new ClientService();

    @Override
    public String executer(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        Utilisateur utilisateur =
                ControleAccesUtil.exigerRole(
                        request, response, Role.ADMIN);

        if (utilisateur == null) {
            return null;
        }

        long id;

        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (Exception e) {
            response.sendError(400, "Identifiant invalide.");
            return null;
        }

        Client client = clientService.trouverParId(id);

        if (client == null) {
            response.sendError(404, "Client introuvable.");
            return null;
        }

        request.setAttribute("client", client);

        return "/WEB-INF/vues/client-details.jsp";
    }
}
