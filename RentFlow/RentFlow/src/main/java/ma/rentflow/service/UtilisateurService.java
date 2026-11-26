
package ma.rentflow.service;

import java.sql.SQLException;

import ma.rentflow.dao.UtilisateurDAO;
import ma.rentflow.dao.UtilisateurDAOImpl;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.util.MotDePasseUtil;

public class UtilisateurService {

    private final UtilisateurDAO utilisateurDAO;

    public UtilisateurService() {
        this.utilisateurDAO = new UtilisateurDAOImpl();
    }

    public Utilisateur authentifier(String email, String motDePasse)
            throws SQLException {

        if (email == null || email.isBlank()
                || motDePasse == null || motDePasse.isBlank()) {
            return null;
        }

        Utilisateur utilisateur =
                utilisateurDAO.trouverParEmail(email.trim());

        if (utilisateur == null || !utilisateur.isActif()) {
            return null;
        }

        boolean valide = MotDePasseUtil.verifier(
                motDePasse,
                utilisateur.getMotDePasse()
        );

        return valide ? utilisateur : null;
    }
}
