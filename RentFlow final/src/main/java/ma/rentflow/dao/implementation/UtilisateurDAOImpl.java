package ma.rentflow.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Optional;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.dao.interfaces.UtilisateurDAO;
import ma.rentflow.exception.DataAccessException;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.modele.enumeration.Role;

/** Implémentation JDBC de UtilisateurDAO. */
public class UtilisateurDAOImpl implements UtilisateurDAO {

    private static final String SELECT =
            "SELECT id, email, mot_de_passe_hash, role, actif, date_creation FROM utilisateurs ";

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        return trouver(SELECT + "WHERE email = ?", email);
    }

    @Override
    public Optional<Utilisateur> findById(int id) {
        return trouver(SELECT + "WHERE id = ?", id);
    }

    @Override
    public boolean existsByEmail(String email, int excludeId) {
        return DaoSupport.existe("SELECT 1 FROM utilisateurs WHERE email = ? AND id <> ? LIMIT 1", email, excludeId);
    }

    @Override
    public int insert(Connection connexion, Utilisateur utilisateur) {
        String sql = "INSERT INTO utilisateurs (email, mot_de_passe_hash, role, actif) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, utilisateur.getEmail());
            ps.setString(2, utilisateur.getMotDePasseHash());
            ps.setString(3, utilisateur.getRole().getCode());
            ps.setBoolean(4, utilisateur.isActif());
            ps.executeUpdate();
            return DaoSupport.cleGeneree(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de l'ajout du compte utilisateur.", e);
        }
    }

    @Override
    public boolean updateEmail(Connection connexion, int id, String email) {
        try (PreparedStatement ps = connexion.prepareStatement("UPDATE utilisateurs SET email = ? WHERE id = ?")) {
            ps.setString(1, email);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la modification de l'email du compte.", e);
        }
    }

    @Override
    public boolean updateMotDePasse(int id, String motDePasseHash) {
        String sql = "UPDATE utilisateurs SET mot_de_passe_hash = ? WHERE id = ?";
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, motDePasseHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la modification du mot de passe.", e);
        }
    }

    @Override
    public boolean delete(Connection connexion, int id) {
        try (PreparedStatement ps = connexion.prepareStatement("DELETE FROM utilisateurs WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la suppression du compte utilisateur.", e);
        }
    }

    private Optional<Utilisateur> trouver(String sql, Object parametre) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setObject(1, parametre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture du compte utilisateur.", e);
        }
    }

    private Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasseHash(rs.getString("mot_de_passe_hash"));
        u.setRole(Role.depuisCode(rs.getString("role")));
        u.setActif(rs.getBoolean("actif"));
        u.setDateCreation(rs.getObject("date_creation", LocalDateTime.class));
        return u;
    }
}