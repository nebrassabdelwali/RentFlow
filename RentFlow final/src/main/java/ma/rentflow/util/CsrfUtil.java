package ma.rentflow.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import static ma.rentflow.util.Constantes.*;

/** Génération et vérification du jeton CSRF (un jeton par session, renouvelé après login). */
public final class CsrfUtil {

    private static final SecureRandom ALEATOIRE = new SecureRandom();
    private static final Object VERROU = new Object();

    private CsrfUtil() {
    }

    /** Renvoie le jeton de la session, en le créant au besoin (y compris avant authentification). */
    public static String obtenirOuCreer(HttpSession session) {
        synchronized (VERROU) {
            Object existant = session.getAttribute(SESSION_CSRF);
            if (existant instanceof String) {
                return (String) existant;
            }
            return regenerer(session);
        }
    }

    /** Nouveau jeton (à appeler juste après le login, avec changeSessionId). */
    public static String regenerer(HttpSession session) {
        byte[] octets = new byte[CSRF_TAILLE_OCTETS];
        ALEATOIRE.nextBytes(octets);
        String jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
        session.setAttribute(SESSION_CSRF, jeton);
        return jeton;
    }

    /** Jeton lu dans le paramètre _csrf, sinon dans l'en-tête X-CSRF-Token. Comparaison en temps constant. */
    public static boolean valider(HttpServletRequest requete) {
        HttpSession session = requete.getSession(false);
        if (session == null) {
            return false;
        }
        Object attendu = session.getAttribute(SESSION_CSRF);
        if (!(attendu instanceof String)) {
            return false;
        }
        String fourni = requete.getParameter(PARAM_CSRF);
        if (fourni == null || fourni.isEmpty()) {
            fourni = requete.getHeader(ENTETE_CSRF);
        }
        if (fourni == null) {
            return false;
        }
        return MessageDigest.isEqual(
                ((String) attendu).getBytes(StandardCharsets.UTF_8),
                fourni.getBytes(StandardCharsets.UTF_8));
    }
}