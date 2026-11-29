
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.util.Constantes;
import ma.rentflow.util.CsrfUtil;

public class LoginCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        // Affichage du formulaire de connexion.
        if ("GET".equalsIgnoreCase(req.getMethod())) {

            Utilisateur courant = CommandSupport.utilisateurCourant(req);

            if (courant != null) {
                return redirectionSelonRole(courant);
            }

            // Créer le jeton CSRF avant l'authentification.
            req.setAttribute(
                    "csrfToken",
                    CsrfUtil.obtenirOuCreer(req.getSession(true))
            );

            return "auth/login";
        }

        // Connexion uniquement par POST.
        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        // Vérifier le jeton CSRF.
        if (!CsrfUtil.valider(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        String email = CommandSupport.lireTexte(req, "email");
        String motDePasse = req.getParameter("mot_de_passe");

        try {
            Utilisateur utilisateur =
                    ApplicationContext.getUtilisateurService()
                            .authentifier(email, motDePasse);

            Integer clientId = null;

            if (utilisateur.isClient()) {

                Client client = ApplicationContext.getClientService()
                        .trouverParUtilisateurId(utilisateur.getId())
                        .orElseThrow(() -> new BusinessException(
                                "Aucun profil client n'est associé à ce compte."
                        ));

                clientId = client.getId();

            } else if (!utilisateur.isAdmin()) {

                throw new BusinessException(
                        "Rôle utilisateur non autorisé."
                );
            }

            // Renouvellement sécurisé de la session.
            HttpSession session = req.getSession(true);
            req.changeSessionId();

            // Régénérer le jeton CSRF après authentification.
            CsrfUtil.regenerer(session);

            // Enregistrer l'utilisateur connecté.
            session.setAttribute(
                    Constantes.SESSION_UTILISATEUR,
                    utilisateur
            );

            if (clientId != null) {
                session.setAttribute(
                        Constantes.SESSION_CLIENT_ID,
                        clientId
                );
            } else {
                session.removeAttribute(
                        Constantes.SESSION_CLIENT_ID
                );
            }

            return redirectionSelonRole(utilisateur);

        } catch (BusinessException e) {

            req.setAttribute("erreur", e.getMessage());

            // Conserver le jeton CSRF pour permettre une nouvelle tentative.
            req.setAttribute(
                    "csrfToken",
                    CsrfUtil.obtenirOuCreer(req.getSession(true))
            );

            return "auth/login";
        }
    }

    private String redirectionSelonRole(Utilisateur utilisateur) {

        if (utilisateur.isAdmin()) {
            return "redirect:/app/dashboard";
        }

        if (utilisateur.isClient()) {
            return "redirect:/app/client/dashboard";
        }

        return "redirect:/app/login";
    }
}
