
package ma.rentflow.dao.interfaces;

import java.sql.Connection;
import java.util.Optional;

import ma.rentflow.modele.Utilisateur;

/**
 * Accès aux données des comptes utilisateurs.
 */
public interface UtilisateurDAO {

    Optional<Utilisateur> findByEmail(String email);

    Optional<Utilisateur> findById(int id);

    boolean existsByEmail(String email, int excludeId);

    int insert(Connection connexion, Utilisateur utilisateur);

    boolean updateEmail(Connection connexion, int id, String email);

    boolean updateMotDePasse(int id, String motDePasseHash);

    boolean delete(Connection connexion, int id);
}
