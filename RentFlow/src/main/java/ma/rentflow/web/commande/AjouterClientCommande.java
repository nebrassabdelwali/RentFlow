
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Client;
import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.ClientService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.Commande;

public class AjouterClientCommande implements Commande {

    private final ClientService clientService =
            new ClientService();

    @Override
    public String executer(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        // Vérifier le rôle ADMIN
        Utilisateur utilisateur =
                ControleAccesUtil.exigerRole(
                        request, response, Role.ADMIN
                );

        if (utilisateur == null) {
            return null;
        }

        // Récupérer les informations du formulaire
        String nom = request.getParameter("nom");
        String prenom = request.getParameter("prenom");
        String email = request.getParameter("email");
        String telephone = request.getParameter("telephone");
        String adresse = request.getParameter("adresse");

        // Créer un nouveau client
        Client client = new Client();

        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail(email);
        client.setTelephone(telephone);
        client.setAdresse(adresse);

        // Ajouter le client
        boolean resultat =
                clientService.ajouterClient(client);

        if (resultat) {
            request.getSession().setAttribute(
                    "messageSucces",
                    "Client ajouté avec succès."
            );
        } else {
            request.setAttribute(
                    "erreur",
                    "Impossible d'ajouter le client. Vérifiez les informations et l'email."
            );

            request.setAttribute("client", client);

            return "/WEB-INF/vues/client-form.jsp";
        }

        return "REDIRECT:/app?action=listerClients";
    }
}
