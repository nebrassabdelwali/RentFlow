package ma.rentflow.util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import static ma.rentflow.util.Constantes.*;

/**
 * Hachage et vérification des mots de passe : PBKDF2WithHmacSHA256 avec sel aléatoire.
 * Format stocké : pbkdf2_sha256$600000$<sel_base64>$<hash_base64>
 * (les paramètres sont dans le hash : on pourra augmenter les itérations plus tard
 * sans invalider les anciens mots de passe).
 */
public final class PasswordUtil {

    private static final SecureRandom ALEATOIRE = new SecureRandom();
    private static final Base64.Encoder ENCODEUR = Base64.getEncoder();
    private static final Base64.Decoder DECODEUR = Base64.getDecoder();

    /** Hash jamais valide, utilisé uniquement pour le calcul factice. Doit rester après les champs ci-dessus. */
    private static final String HASH_FACTICE = hasher("calcul-factice-pour-egaliser-le-temps");

    private PasswordUtil() {
    }

    public static String hasher(String motDePasse) {
        if (motDePasse == null) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être null.");
        }
        char[] caracteres = motDePasse.toCharArray();
        try {
            return hasher(caracteres);
        } finally {
            Arrays.fill(caracteres, '\0');
        }
    }

    /** Le tableau reçu reste la propriété de l'appelant (c'est lui qui l'efface). */
    public static String hasher(char[] motDePasse) {
        if (motDePasse == null) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être null.");
        }
        byte[] sel = new byte[PBKDF2_TAILLE_SEL_OCTETS];
        ALEATOIRE.nextBytes(sel);
        byte[] hash = deriver(motDePasse, sel, PBKDF2_ITERATIONS, PBKDF2_TAILLE_CLE_BITS);
        return PBKDF2_PREFIXE + "$" + PBKDF2_ITERATIONS + "$"
                + ENCODEUR.encodeToString(sel) + "$" + ENCODEUR.encodeToString(hash);
    }

    /** Renvoie false (jamais d'exception) si l'un des paramètres est null ou si le hash est mal formé. */
    public static boolean verifier(String motDePasse, String hashStocke) {
        if (motDePasse == null || hashStocke == null) {
            return false;
        }
        String[] parties = hashStocke.split("\\$", -1);
        if (parties.length != 4 || !PBKDF2_PREFIXE.equals(parties[0])) {
            return false;
        }
        int iterations;
        byte[] sel;
        byte[] attendu;
        try {
            iterations = Integer.parseInt(parties[1]);
            sel = DECODEUR.decode(parties[2]);
            attendu = DECODEUR.decode(parties[3]);
        } catch (IllegalArgumentException e) { // couvre NumberFormatException et Base64 invalide
            return false;
        }
        if (iterations < 1 || iterations > PBKDF2_ITERATIONS_MAX_ACCEPTEES
                || sel.length == 0 || attendu.length == 0) {
            return false;
        }
        char[] caracteres = motDePasse.toCharArray();
        try {
            byte[] calcule = deriver(caracteres, sel, iterations, attendu.length * 8);
            // Comparaison en temps constant : ne révèle pas à partir de quel octet les hash diffèrent.
            return MessageDigest.isEqual(attendu, calcule);
        } catch (RuntimeException e) {
            return false;
        } finally {
            Arrays.fill(caracteres, '\0');
        }
    }

    /**
     * Effectue un calcul PBKDF2 complet sans rien vérifier. Appelé quand l'email est inconnu :
     * le temps de réponse est alors le même que pour un email existant (pas d'énumération de comptes).
     */
    public static void calculFactice() {
        verifier("autre-mot-de-passe-factice", HASH_FACTICE);
    }

    private static byte[] deriver(char[] motDePasse, byte[] sel, int iterations, int tailleCleBits) {
        PBEKeySpec spec = new PBEKeySpec(motDePasse, sel, iterations, tailleCleBits);
        try {
            return SecretKeyFactory.getInstance(PBKDF2_ALGORITHME).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponible sur cette JVM.", e);
        } finally {
            spec.clearPassword(); // efface la copie interne du mot de passe
        }
    }

    /** Utile pour générer les hash de data.sql ; non utilisé par l'application. */
    static byte[] octets(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}