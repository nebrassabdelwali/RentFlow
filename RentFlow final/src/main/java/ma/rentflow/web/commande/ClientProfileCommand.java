
package ma.rentflow.web.commande;

import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Utilisateur;

public class ClientProfileCommand implements Command {

    @Override
    public String execute(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Utilisateur utilisateur =
                CommandSupport.utilisateurCourant(req);

        if (utilisateur == null || utilisateur.getId() <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req, "Veuillez vous reconnecter.");

            return "redirect:/app/login";
        }

        if (!utilisateur.isClient()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        int utilisateurId = utilisateur.getId();
        String methode = req.getMethod();

        if ("GET".equalsIgnoreCase(methode)) {
            return afficherProfil(req, utilisateurId);
        }

        if (!"POST".equalsIgnoreCase(methode)) {
            resp.setHeader("Allow", "GET, POST");
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        Client donnees = new Client();

        donnees.setNom(CommandSupport.lireTexte(req, "nom"));
        donnees.setPrenom(CommandSupport.lireTexte(req, "prenom"));
        donnees.setEmail(CommandSupport.lireTexte(req, "email"));
        donnees.setTelephone(CommandSupport.lireTexte(req, "telephone"));
        donnees.setAdresse(CommandSupport.lireTexte(req, "adresse"));
        donnees.setNumeroPermis(
                CommandSupport.lireTexte(req, "numeroPermis"));

        try {
            ApplicationContext.getClientService()
                    .modifierProfil(utilisateurId, donnees);

            CommandSupport.ajouterFlashSucces(
                    req, "Votre profil a été modifié avec succès.");

            return "redirect:/app/client/profil";

        } catch (BusinessException e) {

            req.setAttribute("erreurs", e.getErreurs());
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("client", donnees);

            return "client/profil";
        }
    }

    private String afficherProfil(
            HttpServletRequest req,
            int utilisateurId) {

        Optional<Client> resultat =
                ApplicationContext.getClientService()
                        .trouverParUtilisateurId(utilisateurId);

        if (resultat.isEmpty()) {
            req.setAttribute(
                    "erreur", "Profil client introuvable.");

            return "client/profil";
        }

        req.setAttribute("client", resultat.get());

        return "client/profil";
    }
}
