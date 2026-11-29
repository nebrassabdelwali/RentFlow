package ma.rentflow.util;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Ajoute les en-têtes de sécurité HTTP à toutes les réponses (CSP stricte D10 incluse). */
public class SecurityHeadersFilter implements Filter {

    private static final String CSP = "default-src 'self'; script-src 'self'; style-src 'self'; "
            + "img-src 'self' data:; font-src 'self'; frame-ancestors 'none'; "
            + "base-uri 'self'; form-action 'self'";

    private static final String PERMISSIONS =
            "geolocation=(), microphone=(), camera=(), payment=(), usb=()";

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        if (req instanceof HttpServletRequest && resp instanceof HttpServletResponse) {
            HttpServletRequest requete = (HttpServletRequest) req;
            HttpServletResponse reponse = (HttpServletResponse) resp;

            reponse.setHeader("Content-Security-Policy", CSP);
            reponse.setHeader("X-Content-Type-Options", "nosniff");
            reponse.setHeader("X-Frame-Options", "DENY");
            reponse.setHeader("Referrer-Policy", "same-origin");
            reponse.setHeader("Permissions-Policy", PERMISSIONS);

            // Pages dynamiques : le bouton « Retour » ne doit pas réafficher une page privée après déconnexion.
            // Les fichiers statiques (css, js, images) restent mis en cache.
            String chemin = requete.getServletPath();
            if (chemin.startsWith("/app") || chemin.startsWith("/test-connexion")) {
                reponse.setHeader("Cache-Control", "no-store");
            }
        }
        chain.doFilter(req, resp);
    }
}