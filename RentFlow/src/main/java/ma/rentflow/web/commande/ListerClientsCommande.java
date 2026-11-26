
package ma.rentflow.web.commande;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Client;
import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.Commande;

public class ListerClientsCommande implements Commande {

    private final ClientService clientService =
            new ClientService();

    @Override
    public String executer(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        // Vérifier que l'utilisateur est ADMIN
        Utilisateur utilisateur =
                ControleAccesUtil.exigerRole(
                        request, response, Role.ADMIN
                );

        if (utilisateur == null) {
            return null;
        }

        // Récupérer le mot-clé de recherche
        String motCle = request.getParameter("recherche");

        // Récupérer la liste des clients
        List<Client> clients =
                clientService.rechercher(motCle);

        // Envoyer les résultats vers la JSP
        request.setAttribute("clients", clients);
        request.setAttribute("recherche", motCle);

        return "/WEB-INF/vues/clients.jsp";
    }
}
