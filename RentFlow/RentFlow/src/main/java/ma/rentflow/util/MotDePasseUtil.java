package ma.rentflow.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MotDePasseUtil {

    private static final String ALGORITHME = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int LONGUEUR_CLE = 256;
    private static final int TAILLE_SEL = 16;

    private MotDePasseUtil() {
    }

    public static String hasher(String motDePasse) {
        if (motDePasse == null || motDePasse.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide.");
        }
        byte[] sel = new byte[TAILLE_SEL];
        new SecureRandom().nextBytes(sel);
        byte[] hash = pbkdf2(motDePasse.toCharArray(), sel);
        return Base64.getEncoder().encodeToString(sel) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifier(String motDePasse, String hashStocke) {
        if (motDePasse == null || hashStocke == null || !hashStocke.contains(":")) {
            return false;
        }
        String[] parties = hashStocke.split(":", 2);
        try {
            byte[] sel = Base64.getDecoder().decode(parties[0]);
            byte[] hashAttendu = Base64.getDecoder().decode(parties[1]);
            byte[] hashCalcule = pbkdf2(motDePasse.toCharArray(), sel);
            return MessageDigest.isEqual(hashAttendu, hashCalcule);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] motDePasse, byte[] sel) {
        PBEKeySpec spec = new PBEKeySpec(motDePasse, sel, ITERATIONS, LONGUEUR_CLE);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHME);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Erreur de hachage PBKDF2", e);
        } finally {
            spec.clearPassword();
        }
    }
}