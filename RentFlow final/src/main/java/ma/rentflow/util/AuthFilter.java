package ma.rentflow.util;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.modele.Utilisateur;

/**
 * Contrôle central de l'authentification, des rôles et des jetons CSRF.
 * Les commandes conservent leurs propres contrôles métier : ce filtre ajoute
 * une barrière commune avant toute exécution de route.
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Aucun état local à initialiser.
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        String path = req.getPathInfo();
        String servletPath = req.getServletPath();

        HttpSession session = req.getSession(false);
        Object value = session == null ? null
                : session.getAttribute(Constantes.SESSION_UTILISATEUR);
        Utilisateur utilisateur = value instanceof Utilisateur
                ? (Utilisateur) value : null;

        // Les seules routes accessibles sans authentification.
        if ("/login".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        if (utilisateur == null) {
            resp.sendRedirect(req.getContextPath() + "/app/login");
            return;
        }

        // Le test de connexion révèle uniquement l'état de l'infrastructure :
        // il est réservé à un administrateur.
        if ("/test-connexion".equals(servletPath) && !utilisateur.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Séparation stricte des espaces. Toute route non-client de /app est admin,
        // à l'exception de la déconnexion et de la page d'accès refusé.
        if (path != null && path.startsWith("/client/")) {
            if (!utilisateur.isClient()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } else if (!"/logout".equals(path) && !"/access-denied".equals(path)) {
            if (!utilisateur.isAdmin()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }

        // Toutes les opérations POST protégées par CSRF.
        // LoginCommand et LogoutCommand vérifient aussi explicitement leur jeton.
        if ("POST".equalsIgnoreCase(req.getMethod())
                && !"/login".equals(path)
                && !CsrfUtil.valider(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Aucun ressource à libérer.
    }
}
