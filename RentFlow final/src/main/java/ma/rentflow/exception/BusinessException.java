package ma.rentflow.exception;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Erreur métier ou de validation, avec un message affichable à l'utilisateur.
 * Elle peut contenir plusieurs erreurs (validation d'un formulaire complet).
 */
public class BusinessException extends Exception {

    private static final long serialVersionUID = 1L;

    private final List<String> erreurs;

    public BusinessException(String message) {
        super(message);
        List<String> liste = new ArrayList<>();
        liste.add(message);
        this.erreurs = Collections.unmodifiableList(liste);
    }

    public BusinessException(List<String> erreurs) {
        super(construireMessage(erreurs));
        List<String> liste = new ArrayList<>();
        if (erreurs != null) {
            liste.addAll(erreurs);
        }
        this.erreurs = Collections.unmodifiableList(liste);
    }

    /** Liste des messages d'erreur (jamais nulle). */
    public List<String> getErreurs() {
        return erreurs;
    }

    private static String construireMessage(List<String> erreurs) {
        if (erreurs == null || erreurs.isEmpty()) {
            return "Les données saisies sont invalides.";
        }
        return String.join(" ", erreurs);
    }
}