package ma.rentflow.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.exception.DataAccessException;

/** Utilitaires internes partagés par les implémentations DAO. */
final class DaoSupport {

    private DaoSupport() {
    }

    static boolean estVide(String texte) {
        return texte == null || texte.trim().isEmpty();
    }

    /**
     * Motif LIKE "contient" sûr : les caractères % _ \ saisis par l'utilisateur
     * sont échappés pour être traités comme du texte ordinaire.
     */
    static String motifContient(String motCle) {
        String nettoye = motCle.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + nettoye + "%";
    }

    /** Affecte les paramètres dans l'ordre (1, 2, 3...). */
    static void lier(PreparedStatement ps, List<Object> parametres) throws SQLException {
        for (int i = 0; i < parametres.size(); i++) {
            ps.setObject(i + 1, parametres.get(i));
        }
    }

    /** Lit la clé primaire générée par le dernier INSERT. */
    static int cleGeneree(PreparedStatement ps) throws SQLException {
        try (ResultSet cles = ps.getGeneratedKeys()) {
            if (cles.next()) {
                return cles.getInt(1);
            }
        }
        throw new SQLException("Aucune clé générée par l'insertion.");
    }

    /** Vrai si la requête renvoie au moins une ligne (connexion propre au test). */
    static boolean existe(String sql, Object... parametres) {
        try (Connection connexion = DatabaseConnection.getConnection()) {
            return existe(connexion, sql, parametres);
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la vérification en base de données.", e);
        }
    }

    /** Vrai si la requête renvoie au moins une ligne (connexion fournie, non fermée). */
    static boolean existe(Connection connexion, String sql, Object... parametres) {
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            lier(ps, Arrays.asList(parametres));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la vérification en base de données.", e);
        }
    }

    /** Exécute un SELECT COUNT(*) et renvoie le résultat. */
    static int compter(String sql, Object... parametres) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            lier(ps, Arrays.asList(parametres));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du comptage en base de données.", e);
        }
    }
}