package ma.rentflow.dao;

import java.sql.Connection;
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

    // Variantes qui utilisent la connexion d'une transaction en cours

    Utilisateur trouverParEmail(Connection cn, String email)
            throws SQLException;

    boolean ajouter(Connection cn, Utilisateur utilisateur)
            throws SQLException;

    boolean modifierIdentiteParClientId(Connection cn, long clientId,
            String nom, String prenom, String email)
            throws SQLException;

    boolean changerMotDePasseParClientId(Connection cn, long clientId,
            String motDePasseHache)
            throws SQLException;

    boolean supprimerParClientId(Connection cn, long clientId)
            throws SQLException;
}
