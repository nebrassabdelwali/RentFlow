package ma.rentflow.web.commande;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.modele.Utilisateur;
import ma.rentflow.util.Constantes;
import ma.rentflow.util.ValidationUtil;

/** Utilitaires partagés par les Commands (aucune règle métier). */
public final class CommandSupport {

    private CommandSupport() {
    }

    public static boolean estPost(HttpServletRequest req) {
        return "POST".equalsIgnoreCase(req.getMethod());
    }

    /** null si absent ou invalide : le Service produit alors le message d'erreur. */
    public static Integer lireEntier(HttpServletRequest req, String nom) {
        return ValidationUtil.parseEntier(req.getParameter(nom));
    }

    /** Texte nettoyé (trim) ; chaîne vide si absent. */
    public static String lireTexte(HttpServletRequest req, String nom) {
        return ValidationUtil.nettoyer(req.getParameter(nom));
    }

    public static void ajouterFlashSucces(HttpServletRequest req, String message) {
        req.getSession().setAttribute(Constantes.SESSION_FLASH_SUCCES, message);
    }

    public static void ajouterFlashErreur(HttpServletRequest req, String message) {
        req.getSession().setAttribute(Constantes.SESSION_FLASH_ERREUR, message);
    }

    public static Utilisateur utilisateurCourant(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Object o = session == null ? null : session.getAttribute(Constantes.SESSION_UTILISATEUR);
        return o instanceof Utilisateur ? (Utilisateur) o : null;
    }

    /** Présent seulement pour un CLIENT. Toujours pris dans la session, jamais dans un formulaire (IDOR). */
    public static Integer clientIdCourant(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Object o = session == null ? null : session.getAttribute(Constantes.SESSION_CLIENT_ID);
        return o instanceof Integer ? (Integer) o : null;
    }

    /** Pour les Commands « écriture seule » : renvoie false (après avoir envoyé 405) si la requête n'est pas un POST. */
    public static boolean exigerPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (estPost(req)) {
            return true;
        }
        resp.setHeader("Allow", "POST");
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        return false;
    }
}