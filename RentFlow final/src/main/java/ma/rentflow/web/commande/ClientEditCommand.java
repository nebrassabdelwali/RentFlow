
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Utilisateur;

public class ClientEditCommand implements Command {

    @Override
    public String execute(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Utilisateur utilisateur = CommandSupport.utilisateurCourant(req);

        if (utilisateur == null) {
            return "redirect:/app/login";
        }

        if (!utilisateur.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        if (!CommandSupport.estPost(req)) {
            return afficherClient(req, resp);
        }

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Integer id = CommandSupport.lireEntier(req, "id");

        if (id == null || id <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req, "Identifiant client invalide.");
            return "redirect:/app/clients";
        }

        Client client = new Client();
        client.setId(id);
        client.setNom(CommandSupport.lireTexte(req, "nom"));
        client.setPrenom(CommandSupport.lireTexte(req, "prenom"));
        client.setEmail(CommandSupport.lireTexte(req, "email"));
        client.setTelephone(CommandSupport.lireTexte(req, "telephone"));
        client.setAdresse(CommandSupport.lireTexte(req, "adresse"));
        client.setNumeroPermis(
                CommandSupport.lireTexte(req, "numeroPermis"));

        try {
            ApplicationContext.getClientService().modifier(client);

            CommandSupport.ajouterFlashSucces(
                    req, "Le client a été modifié avec succès.");

            return "redirect:/app/clients";

        } catch (BusinessException e) {
            req.setAttribute("erreurs", e.getErreurs());
            req.setAttribute("client", client);
            req.setAttribute("mode", "modification");

            return "admin/client-form";
        }
    }

    private String afficherClient(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Integer id = CommandSupport.lireEntier(req, "id");

        if (id == null || id <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req, "Identifiant client invalide.");
            return "redirect:/app/clients";
        }

        return ApplicationContext.getClientService()
                .trouverParId(id)
                .map(client -> {
                    req.setAttribute("client", client);
                    req.setAttribute("mode", "modification");
                    return "admin/client-form";
                })
                .orElseGet(() -> {
                    CommandSupport.ajouterFlashErreur(
                            req, "Client introuvable.");
                    return "redirect:/app/clients";
                });
    }
}
