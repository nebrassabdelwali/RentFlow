
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Utilisateur;

public class ClientAddCommand implements Command {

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
            afficherFormulaire(req);
            return "admin/client-form";
        }

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Client client = new Client();

        client.setNom(CommandSupport.lireTexte(req, "nom"));
        client.setPrenom(CommandSupport.lireTexte(req, "prenom"));
        client.setEmail(CommandSupport.lireTexte(req, "email"));
        client.setTelephone(CommandSupport.lireTexte(req, "telephone"));
        client.setAdresse(CommandSupport.lireTexte(req, "adresse"));
        client.setNumeroPermis(
                CommandSupport.lireTexte(req, "numeroPermis"));

        String motDePasse = req.getParameter("motDePasse");

        try {
            ApplicationContext.getClientService()
                    .creer(client, motDePasse);

            CommandSupport.ajouterFlashSucces(
                    req, "Le client a été ajouté avec succès.");

            return "redirect:/app/clients";

        } catch (BusinessException e) {
            req.setAttribute("erreurs", e.getErreurs());
            req.setAttribute("client", client);

            afficherFormulaire(req);

            return "admin/client-form";
        }
    }

    private void afficherFormulaire(HttpServletRequest req) {
        req.setAttribute("client", new Client());
        req.setAttribute("mode", "ajout");
    }
}
