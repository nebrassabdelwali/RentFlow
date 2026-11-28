package ma.rentflow.service;

import java.sql.SQLException;
import java.util.Locale;

import ma.rentflow.dao.UtilisateurDAO;
import ma.rentflow.dao.UtilisateurDAOImpl;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.util.MotDePasseUtil;

public class UtilisateurService {

    // Hash d'un faux mot de passe : le calcul est le même quand l'email
    // n'existe pas, donc le temps de réponse ne révèle pas les emails inscrits.
    private static final String HASH_FACTICE =
            MotDePasseUtil.hasher("mot-de-passe-factice");

    private final UtilisateurDAO utilisateurDAO;

    public UtilisateurService() {
        this(new UtilisateurDAOImpl());
    }

    public UtilisateurService(UtilisateurDAO utilisateurDAO) {
        this.utilisateurDAO = utilisateurDAO;
    }

    // Renvoie l'utilisateur sans son mot de passe, ou null si les
    // identifiants sont faux ou si le compte est désactivé.
    public Utilisateur authentifier(String email, String motDePasse)
            throws SQLException {

        if (email == null || email.isBlank()
                || motDePasse == null || motDePasse.isBlank()) {
            return null;
        }

        Utilisateur utilisateur = utilisateurDAO.trouverParEmail(
                email.trim().toLowerCase(Locale.ROOT));

        String hash = utilisateur == null
                ? HASH_FACTICE
                : utilisateur.getMotDePasse();

        boolean motDePasseCorrect =
                MotDePasseUtil.verifier(motDePasse, hash);

        if (utilisateur == null
                || !utilisateur.isActif()
                || !motDePasseCorrect) {
            return null;
        }

        utilisateur.setMotDePasse(null);

        return utilisateur;
    }
}
