package ma.rentflow.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.dao.interfaces.CategorieDAO;
import ma.rentflow.exception.DataAccessException;
import ma.rentflow.modele.Categorie;

/** Implémentation JDBC de CategorieDAO. */
public class CategorieDAOImpl implements CategorieDAO {

    private static final String SELECT_AVEC_COMPTEUR =
            "SELECT c.id, c.nom, c.description, COUNT(v.id) AS nb_vehicules "
            + "FROM categories c LEFT JOIN vehicules v ON v.categorie_id = c.id ";

    private static final String GROUPE = "GROUP BY c.id, c.nom, c.description ";

    @Override
    public List<Categorie> findAll() {
        String sql = SELECT_AVEC_COMPTEUR + GROUPE + "ORDER BY c.nom";
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            List<Categorie> liste = new ArrayList<>();
            while (rs.next()) {
                liste.add(map(rs));
            }
            return liste;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture des catégories.", e);
        }
    }

    @Override
    public Optional<Categorie> findById(int id) {
        String sql = SELECT_AVEC_COMPTEUR + "WHERE c.id = ? " + GROUPE;
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture de la catégorie.", e);
        }
    }

    @Override
    public boolean existsByNom(String nom, int excludeId) {
        return DaoSupport.existe("SELECT 1 FROM categories WHERE nom = ? AND id <> ? LIMIT 1", nom, excludeId);
    }

    @Override
    public int insert(Categorie categorie) {
        String sql = "INSERT INTO categories (nom, description) VALUES (?, ?)";
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categorie.getNom());
            ps.setString(2, categorie.getDescription());
            ps.executeUpdate();
            return DaoSupport.cleGeneree(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de l'ajout de la catégorie.", e);
        }
    }

    @Override
    public boolean update(Categorie categorie) {
        String sql = "UPDATE categories SET nom = ?, description = ? WHERE id = ?";
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, categorie.getNom());
            ps.setString(2, categorie.getDescription());
            ps.setInt(3, categorie.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la modification de la catégorie.", e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la suppression de la catégorie.", e);
        }
    }

    @Override
    public int countVehicules(int categorieId) {
        return DaoSupport.compter("SELECT COUNT(*) FROM vehicules WHERE categorie_id = ?", categorieId);
    }

    private Categorie map(ResultSet rs) throws SQLException {
        Categorie c = new Categorie();
        c.setId(rs.getInt("id"));
        c.setNom(rs.getString("nom"));
        c.setDescription(rs.getString("description"));
        c.setNombreVehicules(rs.getInt("nb_vehicules"));
        return c;
    }
}