
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Client;
import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.Commande;

public class ModifierClientCommande implements Commande {

    private final ClientService clientService = new ClientService();

    @Override
    public String executer(HttpServletRequest request,
                           HttpServletResponse response) throws Exception {

        // Vérifier que l'utilisateur est ADMIN
        Utilisateur utilisateur = ControleAccesUtil.exigerRole(
                request, response, Role.ADMIN);

        if (utilisateur == null) {
            return null;
        }

        // Récupérer l'identifiant du client
        long id;

        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant du client invalide."
            );
            return null;
        }

        // GET : afficher le formulaire avec les anciennes informations
        if ("GET".equalsIgnoreCase(request.getMethod())) {

            Client client = clientService.trouverParId(id);

            if (client == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Client introuvable."
                );
                return null;
            }

            request.setAttribute("client", client);

            return "/WEB-INF/vues/client-form.jsp";
        }

        // POST : récupérer les nouvelles informations
        Client client = new Client();

        client.setId(id);
        client.setNom(request.getParameter("nom"));
        client.setPrenom(request.getParameter("prenom"));
        client.setEmail(request.getParameter("email"));
        client.setTelephone(request.getParameter("telephone"));
        client.setAdresse(request.getParameter("adresse"));

        boolean resultat = clientService.modifierClient(client);

        if (resultat) {

            request.getSession().setAttribute(
                    "messageSucces",
                    "Client modifié avec succès."
            );

            return "REDIRECT:/app?action=listerClients";

        } else {

            request.setAttribute(
                    "erreur",
                    "Modification impossible. Vérifiez les informations et l'email."
            );

            request.setAttribute("client", client);

            return "/WEB-INF/vues/client-form.jsp";
        }
    }
}
