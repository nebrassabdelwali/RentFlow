package ma.rentflow.util;

import java.time.ZoneId;

/**
 * Source de vérité unique : clés de session, rôles, paramètres PBKDF2, limites de validation.
 * Classe utilitaire non instanciable.
 */
public final class Constantes {

    private Constantes() {
    }

    // ---- Clés de session (D8) ----
    public static final String SESSION_UTILISATEUR = "utilisateur";
    public static final String SESSION_CLIENT_ID = "clientId";
    public static final String SESSION_CSRF = "csrfToken";
    public static final String SESSION_FLASH_SUCCES = "flashSucces";
    public static final String SESSION_FLASH_ERREUR = "flashErreur";

    // ---- CSRF ----
    public static final String PARAM_CSRF = "_csrf";
    public static final String ENTETE_CSRF = "X-CSRF-Token";
    public static final int CSRF_TAILLE_OCTETS = 32;

    // ---- Rôles (valeurs stockées en base) ----
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CLIENT = "CLIENT";

    // ---- PBKDF2 (D5) ----
    public static final String PBKDF2_ALGORITHME = "PBKDF2WithHmacSHA256";
    public static final String PBKDF2_PREFIXE = "pbkdf2_sha256";
    public static final int PBKDF2_ITERATIONS = 600_000;
    public static final int PBKDF2_TAILLE_SEL_OCTETS = 16;
    public static final int PBKDF2_TAILLE_CLE_BITS = 256;
    /** Plafond accepté à la vérification : protège contre un hash corrompu qui bloquerait le serveur. */
    public static final int PBKDF2_ITERATIONS_MAX_ACCEPTEES = 5_000_000;

    // ---- Politique de mot de passe (D5) ----
    public static final int MDP_LONGUEUR_MIN = 8;
    public static final int MDP_LONGUEUR_MAX = 128;

    // ---- Limites de validation ----
    public static final int EMAIL_LONGUEUR_MAX = 150;
    public static final int TELEPHONE_CHIFFRES_MIN = 8;
    public static final int TELEPHONE_CHIFFRES_MAX = 15;
    public static final int PHOTO_LONGUEUR_MAX = 255;
    public static final String PHOTO_PAR_DEFAUT = "images/vehicules/default.svg";
    public static final int DUREE_MAX_LOCATION_JOURS = 90;

    // ---- Tableaux de bord ----
    public static final int TAILLE_PAGE_DASHBOARD = 5;

    // ---- Dates : « aujourd'hui » est calculé dans le fuseau du Maroc ----
    public static final ZoneId FUSEAU = ZoneId.of("Africa/Casablanca");

    // ---- Anti force brute (LoginThrottle) ----
    public static final int THROTTLE_MAX_ECHECS = 5;
    public static final long THROTTLE_DUREE_MS = 15L * 60L * 1000L;
    public static final int THROTTLE_MAX_ENTREES = 50_000;
}