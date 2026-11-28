package ma.rentflow.web.commande.auth;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.UtilisateurService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.Vue;

// GET /app/login : formulaire de connexion
// POST /app/login : vérification des identifiants et ouverture de la session
public class LoginCommand implements Command {

    public static final String VUE_LOGIN = "/WEB-INF/vues/auth/login.jsp";

    private final UtilisateurService service = new UtilisateurService();

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        if (!"POST".equalsIgnoreCase(request.getMethod())) {

            Utilisateur dejaConnecte =
                    ControleAccesUtil.getUtilisateurConnecte(request);

            if (dejaConnecte != null) {
                Vue.rediriger(request, response, accueil(dejaConnecte));
                return;
            }

            Vue.afficher(request, response, VUE_LOGIN);
            return;
        }

        Utilisateur utilisateur;

        try {
            utilisateur = service.authentifier(
                    request.getParameter("email"),
                    request.getParameter("motDePasse"));

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données.", e);
        }

        if (utilisateur == null) {
            request.setAttribute("erreur",
                    "Email ou mot de passe incorrect.");
            Vue.afficher(request, response, VUE_LOGIN);
            return;
        }

        // Détruire l'ancienne session (protection contre la fixation de session)
        HttpSession ancienneSession = request.getSession(false);

        if (ancienneSession != null) {
            ancienneSession.invalidate();
        }

        HttpSession session = request.getSession(true);

        session.setAttribute("utilisateur", utilisateur);
        session.setAttribute("role", utilisateur.getRole());

        // Jeton anti-CSRF lu par les formulaires POST
        ControleAccesUtil.creerJeton(request);

        Vue.rediriger(request, response, accueil(utilisateur));
    }

    // Redirection selon le rôle
    private String accueil(Utilisateur utilisateur) {

        return utilisateur.getRole() == Role.ADMIN
                ? "/app/admin"
                : "/app/espace-client";
    }
}
