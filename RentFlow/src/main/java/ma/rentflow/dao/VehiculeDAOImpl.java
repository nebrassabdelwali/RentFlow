package ma.rentflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ma.rentflow.model.Vehicule;
import ma.rentflow.util.DBConnection;

/** Implementation JDBC. La Connection injectee n'est pas fermee par cette classe. */
public class VehiculeDAOImpl implements VehiculeDAO {
    private final Connection connection;

    public VehiculeDAOImpl(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("La connexion BD ne doit pas etre null.");
        }
        this.connection = connection;
    }

    /** Constructeur pratique; la connexion est alors creee par DBConnection. */
    public VehiculeDAOImpl() {
        this(DBConnection.getConnection());
    }

    @Override
    public boolean ajouter(Vehicule vehicule) {
        String sql = "INSERT INTO vehicules "
                + "(categorie_id, marque, modele, immatriculation, prix_journalier, statut, description, photo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplirParametres(ps, vehicule);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'ajout du vehicule.", e);
        }
    }

    @Override
    public boolean modifier(Vehicule vehicule) {
        String sql = "UPDATE vehicules SET categorie_id=?, marque=?, modele=?, immatriculation=?, "
                + "prix_journalier=?, statut=?, description=?, photo=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplirParametres(ps, vehicule);
            ps.setInt(9, vehicule.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la modification du vehicule.", e);
        }
    }

    private void remplirParametres(PreparedStatement ps, Vehicule v) throws SQLException {
        ps.setInt(1, v.getCategorieId());
        ps.setString(2, v.getMarque());
        ps.setString(3, v.getModele());
        ps.setString(4, v.getImmatriculation());
        ps.setDouble(5, v.getPrixJournalier());
        ps.setString(6, v.getStatut());
        ps.setString(7, v.getDescription());
        ps.setString(8, v.getPhoto());
    }

    @Override
    public boolean supprimer(int id) {
        String sql = "DELETE FROM vehicules WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du vehicule.", e);
        }
    }

    @Override
    public Vehicule findById(int id) {
        String sql = "SELECT * FROM vehicules WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du vehicule par ID.", e);
        }
    }

    @Override
    public List<Vehicule> findAll() {
        String sql = "SELECT * FROM vehicules ORDER BY id DESC";
        List<Vehicule> vehicules = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                vehicules.add(mapResultSet(rs));
            }
            return vehicules;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recuperation des vehicules.", e);
        }
    }

    @Override
    public List<Vehicule> rechercher(String motCle) {
        String sql = "SELECT * FROM vehicules WHERE marque LIKE ? OR modele LIKE ? "
                + "OR immatriculation LIKE ? ORDER BY id DESC";
        List<Vehicule> vehicules = new ArrayList<>();
        String recherche = "%" + (motCle == null ? "" : motCle.trim()) + "%";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, recherche);
            ps.setString(2, recherche);
            ps.setString(3, recherche);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehicules.add(mapResultSet(rs));
                }
            }
            return vehicules;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche des vehicules.", e);
        }
    }

    @Override
    public List<Vehicule> filtrerParCategorie(int categorieId) {
        String sql = "SELECT * FROM vehicules WHERE categorie_id=? ORDER BY id DESC";
        List<Vehicule> vehicules = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categorieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehicules.add(mapResultSet(rs));
                }
            }
            return vehicules;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du filtrage par categorie.", e);
        }
    }

    private Vehicule mapResultSet(ResultSet rs) throws SQLException {
        Vehicule v = new Vehicule();
        v.setId(rs.getInt("id"));
        v.setCategorieId(rs.getInt("categorie_id"));
        v.setMarque(rs.getString("marque"));
        v.setModele(rs.getString("modele"));
        v.setImmatriculation(rs.getString("immatriculation"));
        v.setPrixJournalier(rs.getDouble("prix_journalier"));
        v.setStatut(rs.getString("statut"));
        v.setDescription(rs.getString("description"));
        v.setPhoto(rs.getString("photo"));
        return v;
    }
}
