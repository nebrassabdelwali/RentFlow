
package ma.rentflow.dao;

import java.sql.SQLException;

import ma.rentflow.modele.Utilisateur;
import ma.rentflow.modele.Role;

public interface UtilisateurDAO {

    Utilisateur trouverParEmail(String email)
            throws SQLException;

    Utilisateur trouverParId(long id)
            throws SQLException;

    boolean ajouter(Utilisateur utilisateur)
            throws SQLException;

    boolean modifier(Utilisateur utilisateur)
            throws SQLException;

    boolean supprimer(long id)
            throws SQLException;

    int compterUtilisateurs()
            throws SQLException;

    int compterParRole(Role role)
            throws SQLException;

    int compterParEtat(boolean actif)
            throws SQLException;
}

