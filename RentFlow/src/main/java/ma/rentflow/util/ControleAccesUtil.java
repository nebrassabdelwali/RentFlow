
package ma.rentflow.util;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;

public final class ControleAccesUtil {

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
                request.getContextPath() + "/app?action=connexion"
            );

            return null;
        }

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
}
