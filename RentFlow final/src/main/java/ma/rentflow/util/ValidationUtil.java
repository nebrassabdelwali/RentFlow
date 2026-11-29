package ma.rentflow.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Pattern;

import static ma.rentflow.util.Constantes.*;

/** Validations et conversions pures : statiques, sans état, sans exception. */
public final class ValidationUtil {

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    /** Nombre décimal simple : borne la taille pour éviter les exposants géants (ex. 1E999999999). */
    private static final Pattern DECIMAL = Pattern.compile("^-?\\d{1,12}([.]\\d{1,6})?$");

    /** Liste blanche de caractères pour un chemin d'image relatif (pas de schéma, pas de \ ni d'espace). */
    private static final Pattern CHEMIN_PHOTO = Pattern.compile("^[A-Za-z0-9_./-]+$");

    private static final String[] EXTENSIONS_PHOTO = {".jpg", ".jpeg", ".png", ".webp", ".svg"};

    private ValidationUtil() {
    }

    public static boolean estVide(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** trim ; null devient chaîne vide. */
    public static String nettoyer(String s) {
        return s == null ? "" : s.trim();
    }

    public static boolean longueurMax(String s, int max) {
        return s == null || s.length() <= max;
    }

    public static boolean emailValide(String email) {
        return email != null && email.length() <= EMAIL_LONGUEUR_MAX && EMAIL.matcher(email).matches();
    }

    /** 8 à 15 chiffres ; espaces, points et tirets tolérés ; « + » autorisé seulement en première position. */
    public static boolean telephoneValide(String tel) {
        if (tel == null) {
            return false;
        }
        String t = tel.trim();
        int chiffres = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c >= '0' && c <= '9') {
                chiffres++;
            } else if (c == '+' && i == 0) {
                continue;
            } else if (c != ' ' && c != '.' && c != '-') {
                return false;
            }
        }
        return chiffres >= TELEPHONE_CHIFFRES_MIN && chiffres <= TELEPHONE_CHIFFRES_MAX;
    }

    /** Politique D5 : 8 à 128 caractères, au moins une minuscule, une majuscule et un chiffre. */
    public static boolean motDePasseConforme(String mdp) {
        if (mdp == null || mdp.length() < MDP_LONGUEUR_MIN || mdp.length() > MDP_LONGUEUR_MAX) {
            return false;
        }
        boolean minuscule = false;
        boolean majuscule = false;
        boolean chiffre = false;
        for (int i = 0; i < mdp.length(); i++) {
            char c = mdp.charAt(i);
            if (Character.isLowerCase(c)) {
                minuscule = true;
            } else if (Character.isUpperCase(c)) {
                majuscule = true;
            } else if (Character.isDigit(c)) {
                chiffre = true;
            }
        }
        return minuscule && majuscule && chiffre;
    }

    /** ISO yyyy-MM-dd strict (le 30 février est refusé). null si invalide. */
    public static LocalDate parseDate(String s) {
        if (estVide(s)) {
            return null;
        }
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static Integer parseEntier(String s) {
        if (estVide(s)) {
            return null;
        }
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Accepte la virgule ; résultat à 2 décimales HALF_UP ; null si invalide. */
    public static BigDecimal parseDecimal(String s) {
        if (estVide(s)) {
            return null;
        }
        String t = s.trim().replace(',', '.');
        if (!DECIMAL.matcher(t).matches()) {
            return null;
        }
        return new BigDecimal(t).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * D4 : vide = valide (image par défaut). Sinon chemin relatif, extension autorisée,
     * sans « .. », sans « / » initial, sans schéma (« : » interdit par la liste blanche).
     */
    public static boolean photoValide(String photo) {
        if (estVide(photo)) {
            return true;
        }
        String p = photo.trim();
        if (p.length() > PHOTO_LONGUEUR_MAX || p.contains("..")) return false;
        // Sources distantes limitées à Wikimedia Commons : aucune URL arbitraire.
        if (p.startsWith("https://upload.wikimedia.org/wikipedia/commons/")) {
            return p.matches("https://upload\\.wikimedia\\.org/wikipedia/commons/[A-Za-z0-9/_-]+\\.(?i:jpe?g|png|webp)");
        }
        if (p.startsWith("/") || !CHEMIN_PHOTO.matcher(p).matches()) return false;
        String minuscules = p.toLowerCase(Locale.ROOT);
        for (String extension : EXTENSIONS_PHOTO) {
            if (minuscules.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
}