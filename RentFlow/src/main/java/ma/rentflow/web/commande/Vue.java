package ma.rentflow.web.commande;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Navigation commune aux commandes du module Clients et authentification
public final class Vue {

    private Vue() {
        // Classe utilitaire
    }

    // Afficher une JSP (forward)
    public static void afficher(HttpServletRequest request,
                                HttpServletResponse response,
                                String chemin)
            throws ServletException, IOException {

        request.getRequestDispatcher(chemin).forward(request, response);
    }

    // Rediriger vers une URL de l'application (Post/Redirect/Get)
    public static void rediriger(HttpServletRequest request,
                                 HttpServletResponse response,
                                 String chemin) throws IOException {

        response.sendRedirect(request.getContextPath() + chemin);
    }
}
