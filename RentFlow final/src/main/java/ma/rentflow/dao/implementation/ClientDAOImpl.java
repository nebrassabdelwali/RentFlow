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
import ma.rentflow.dao.interfaces.ClientDAO;
import ma.rentflow.exception.DataAccessException;
import ma.rentflow.modele.Client;

/** Implémentation JDBC de ClientDAO. */
public class ClientDAOImpl implements ClientDAO {

    private static final String SELECT =
            "SELECT id, utilisateur_id, nom, prenom, email, telephone, adresse, numero_permis FROM clients ";

    @Override
    public List<Client> rechercher(String motCle) {
        StringBuilder sql = new StringBuilder(SELECT);
        List<Object> params = new ArrayList<>();
        if (!DaoSupport.estVide(motCle)) {
            sql.append("WHERE nom LIKE ? OR prenom LIKE ? OR email LIKE ? OR telephone LIKE ? "
                    + "OR numero_permis LIKE ? OR CONCAT(prenom, ' ', nom) LIKE ? ");
            String motif = DaoSupport.motifContient(motCle);
            for (int i = 0; i < 6; i++) {
                params.add(motif);
            }
        }
        sql.append("ORDER BY nom, prenom, id");

        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql.toString())) {
            DaoSupport.lier(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<Client> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(map(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la recherche des clients.", e);
        }
    }

    @Override
    public Optional<Client> findById(int id) {
        return trouver(SELECT + "WHERE id = ?", id);
    }

    @Override
    public Optional<Client> findByUtilisateurId(int utilisateurId) {
        return trouver(SELECT + "WHERE utilisateur_id = ?", utilisateurId);
    }

    @Override
    public boolean existsByEmail(String email, int excludeId) {
        return DaoSupport.existe("SELECT 1 FROM clients WHERE email = ? AND id <> ? LIMIT 1", email, excludeId);
    }

    @Override
    public boolean existsByNumeroPermis(String numeroPermis, int excludeId) {
        return DaoSupport.existe("SELECT 1 FROM clients WHERE numero_permis = ? AND id <> ? LIMIT 1",
                numeroPermis, excludeId);
    }

    @Override
    public int insert(Connection connexion, Client client) {
        String sql = "INSERT INTO clients (utilisateur_id, nom, prenom, email, telephone, adresse, numero_permis) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, client.getUtilisateurId());
            ps.setString(2, client.getNom());
            ps.setString(3, client.getPrenom());
            ps.setString(4, client.getEmail());
            ps.setString(5, client.getTelephone());
            ps.setString(6, client.getAdresse());
            ps.setString(7, client.getNumeroPermis());
            ps.executeUpdate();
            return DaoSupport.cleGeneree(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de l'ajout du client.", e);
        }
    }

    @Override
    public boolean update(Connection connexion, Client client) {
        String sql = "UPDATE clients SET nom = ?, prenom = ?, email = ?, telephone = ?, adresse = ?, "
                + "numero_permis = ? WHERE id = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            ps.setString(5, client.getAdresse());
            ps.setString(6, client.getNumeroPermis());
            ps.setInt(7, client.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la modification du client.", e);
        }
    }

    @Override
    public boolean delete(Connection connexion, int id) {
        try (PreparedStatement ps = connexion.prepareStatement("DELETE FROM clients WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la suppression du client.", e);
        }
    }

    private Optional<Client> trouver(String sql, int parametre) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, parametre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture du client.", e);
        }
    }

    private Client map(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setUtilisateurId(rs.getInt("utilisateur_id"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        c.setAdresse(rs.getString("adresse"));
        c.setNumeroPermis(rs.getString("numero_permis"));
        return c;
    }
}