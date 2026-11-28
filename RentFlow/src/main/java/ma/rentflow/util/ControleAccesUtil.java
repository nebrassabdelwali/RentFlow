package ma.rentflow.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;

public final class ControleAccesUtil {

    private static final String ATTRIBUT_JETON = "csrf";
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private ControleAccesUtil() {
        // Classe utilitaire
    }

    // Récupérer l'utilisateur connecté
    public static Utilisateur getUtilisateurConnecte(
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object objet = session.getAttribute("utilisateur");

        if (objet instanceof Utilisateur) {
            return (Utilisateur) objet;
        }

        return null;
    }

    // Vérifier si l'utilisateur est connecté
    public static Utilisateur exigerConnecte(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        Utilisateur utilisateur = getUtilisateurConnecte(request);

        if (utilisateur == null) {

            response.sendRedirect(
                request.getContextPath() + "/app/login"
            );

            return null;
        }

        // Une page privée ne doit pas rester en cache après la déconnexion
        response.setHeader("Cache-Control", "no-store");

        return utilisateur;
    }

    // Vérifier le rôle de l'utilisateur
    public static Utilisateur exigerRole(
            HttpServletRequest request,
            HttpServletResponse response,
            Role... rolesAutorises) throws IOException {

        Utilisateur utilisateur =
                exigerConnecte(request, response);

        if (utilisateur == null) {
            return null;
        }

        for (Role role : rolesAutorises) {

            if (utilisateur.getRole() == role) {
                return utilisateur;
            }
        }

        response.sendError(
            HttpServletResponse.SC_FORBIDDEN,
            "Accès refusé : droits insuffisants."
        );

        return null;
    }

    // Vérifier le rôle ET le jeton anti-CSRF d'un formulaire POST
    public static Utilisateur exigerRolePost(
            HttpServletRequest request,
            HttpServletResponse response,
            Role... rolesAutorises) throws IOException {

        Utilisateur utilisateur =
                exigerRole(request, response, rolesAutorises);

        if (utilisateur == null) {
            return null;
        }

        if (!jetonValide(request)) {
            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Formulaire invalide ou expiré. Rechargez la page."
            );
            return null;
        }

        return utilisateur;
    }

    // Créer le jeton anti-CSRF de la session (à la connexion)
    public static void creerJeton(HttpServletRequest request) {

        byte[] octets = new byte[32];
        ALEATOIRE.nextBytes(octets);

        String jeton = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(octets);

        request.getSession().setAttribute(ATTRIBUT_JETON, jeton);
    }

    // Comparer le jeton reçu avec celui de la session
    public static boolean jetonValide(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return false;
        }

        Object attendu = session.getAttribute(ATTRIBUT_JETON);
        String recu = request.getParameter(ATTRIBUT_JETON);

        if (!(attendu instanceof String) || recu == null) {
            return false;
        }

        return MessageDigest.isEqual(
            ((String) attendu).getBytes(StandardCharsets.UTF_8),
            recu.getBytes(StandardCharsets.UTF_8)
        );
    }
}
