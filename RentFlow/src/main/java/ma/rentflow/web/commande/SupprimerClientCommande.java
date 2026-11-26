
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.Commande;

public class SupprimerClientCommande implements Commande {

    private final ClientService clientService = new ClientService();

    @Override
    public String executer(HttpServletRequest request,
                           HttpServletResponse response) throws Exception {

        // Vérifier les droits ADMIN
        Utilisateur utilisateur = ControleAccesUtil.exigerRole(
                request, response, Role.ADMIN);

        if (utilisateur == null) {
            return null;
        }

        // Vérifier que la suppression utilise POST
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.sendError(
                    HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "Méthode non autorisée."
            );
            return null;
        }

        // Récupérer l'identifiant
        long id;

        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide."
            );
            return null;
        }

        // Supprimer le client
        boolean resultat = clientService.supprimerClient(id);

        if (resultat) {

            request.getSession().setAttribute(
                    "messageSucces",
                    "Client supprimé avec succès."
            );

        } else {

            request.getSession().setAttribute(
                    "messageErreur",
                    "Impossible de supprimer ce client."
            );
        }

        return "REDIRECT:/app?action=listerClients";
    }
}
