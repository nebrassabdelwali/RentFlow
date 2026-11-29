package ma.rentflow.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.dao.interfaces.VehiculeDAO;
import ma.rentflow.exception.DataAccessException;
import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutLocation;
import ma.rentflow.modele.enumeration.StatutVehicule;

/** Implémentation JDBC de VehiculeDAO. */
public class VehiculeDAOImpl implements VehiculeDAO {

    private static final String COLONNES =
            "v.id, v.categorie_id, v.marque, v.modele, v.immatriculation, v.prix_journalier, "
            + "v.description, v.photo, v.statut";

    private static final String SELECT_AVEC_CATEGORIE =
            "SELECT " + COLONNES + ", c.nom AS categorie_nom "
            + "FROM vehicules v JOIN categories c ON c.id = v.categorie_id ";

    @Override
    public List<Vehicule> rechercher(String motCle, Integer categorieId, StatutVehicule statut) {
        StringBuilder sql = new StringBuilder(SELECT_AVEC_CATEGORIE).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        ajouterFiltreMotCle(sql, params, motCle);
        if (categorieId != null) {
            sql.append("AND v.categorie_id = ? ");
            params.add(categorieId);
        }
        if (statut != null) {
            sql.append("AND v.statut = ? ");
            params.add(statut.getCode());
        }
        sql.append("ORDER BY v.marque, v.modele, v.id");
        return lister(sql.toString(), params);
    }

    @Override
    public List<Vehicule> rechercherDisponibles(String motCle, Integer categorieId, LocalDate debut, LocalDate fin) {
        StringBuilder sql = new StringBuilder(SELECT_AVEC_CATEGORIE).append("WHERE v.statut = ? ");
        List<Object> params = new ArrayList<>();
        params.add(StatutVehicule.DISPONIBLE.getCode());
        ajouterFiltreMotCle(sql, params, motCle);
        if (categorieId != null) {
            sql.append("AND v.categorie_id = ? ");
            params.add(categorieId);
        }
        if (debut != null && fin != null) {
            // Exclut les véhicules ayant une location non annulée qui chevauche [debut, fin[
            sql.append("AND NOT EXISTS (SELECT 1 FROM locations l WHERE l.vehicule_id = v.id "
                    + "AND l.statut <> ? AND l.date_debut < ? AND l.date_fin > ?) ");
            params.add(StatutLocation.ANNULEE.getCode());
            params.add(fin);
            params.add(debut);
        }
        sql.append("ORDER BY v.marque, v.modele, v.id");
        return lister(sql.toString(), params);
    }

    @Override
    public Optional<Vehicule> findById(int id) {
        List<Vehicule> liste = lister(SELECT_AVEC_CATEGORIE + "WHERE v.id = ?", List.of(id));
        return liste.isEmpty() ? Optional.empty() : Optional.of(liste.get(0));
    }

    @Override
    public Optional<Vehicule> findByIdForUpdate(Connection connexion, int id) {
        // Pas de jointure : seule la ligne du véhicule est verrouillée.
        String sql = "SELECT " + COLONNES + " FROM vehicules v WHERE v.id = ? FOR UPDATE";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs, false)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du verrouillage du véhicule.", e);
        }
    }

    @Override
    public boolean existsByImmatriculation(String immatriculation, int excludeId) {
        return DaoSupport.existe("SELECT 1 FROM vehicules WHERE immatriculation = ? AND id <> ? LIMIT 1",
                immatriculation, excludeId);
    }

    @Override
    public int insert(Vehicule vehicule) {
        String sql = "INSERT INTO vehicules (categorie_id, marque, modele, immatriculation, prix_journalier, "
                + "description, photo, statut) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, vehicule.getCategorieId());
            ps.setString(2, vehicule.getMarque());
            ps.setString(3, vehicule.getModele());
            ps.setString(4, vehicule.getImmatriculation());
            ps.setBigDecimal(5, vehicule.getPrixJournalier());
            ps.setString(6, vehicule.getDescription());
            ps.setString(7, vehicule.getPhoto());
            ps.setString(8, vehicule.getStatut().getCode());
            ps.executeUpdate();
            return DaoSupport.cleGeneree(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de l'ajout du véhicule.", e);
        }
    }

    @Override
    public boolean update(Vehicule vehicule) {
        String sql = "UPDATE vehicules SET categorie_id = ?, marque = ?, modele = ?, immatriculation = ?, "
                + "prix_journalier = ?, description = ?, photo = ?, statut = ? WHERE id = ?";
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, vehicule.getCategorieId());
            ps.setString(2, vehicule.getMarque());
            ps.setString(3, vehicule.getModele());
            ps.setString(4, vehicule.getImmatriculation());
            ps.setBigDecimal(5, vehicule.getPrixJournalier());
            ps.setString(6, vehicule.getDescription());
            ps.setString(7, vehicule.getPhoto());
            ps.setString(8, vehicule.getStatut().getCode());
            ps.setInt(9, vehicule.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la modification du véhicule.", e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement("DELETE FROM vehicules WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la suppression du véhicule.", e);
        }
    }

    private void ajouterFiltreMotCle(StringBuilder sql, List<Object> params, String motCle) {
        if (!DaoSupport.estVide(motCle)) {
            sql.append("AND (v.marque LIKE ? OR v.modele LIKE "
                    + "OR CONCAT(v.marque, ' ', v.modele) LIKE ? OR v.immatriculation LIKE ?) ");
            String motif = DaoSupport.motifContient(motCle);
            params.add(motif);
            params.add(motif);
            params.add(motif);
            params.add(motif);
        }
    }

    private List<Vehicule> lister(String sql, List<Object> params) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            DaoSupport.lier(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<Vehicule> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(map(rs, true));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture des véhicules.", e);
        }
    }

    private Vehicule map(ResultSet rs, boolean avecCategorie) throws SQLException {
        Vehicule v = new Vehicule();
        v.setId(rs.getInt("id"));
        v.setCategorieId(rs.getInt("categorie_id"));
        v.setMarque(rs.getString("marque"));
        v.setModele(rs.getString("modele"));
        v.setImmatriculation(rs.getString("immatriculation"));
        v.setPrixJournalier(rs.getBigDecimal("prix_journalier"));
        v.setDescription(rs.getString("description"));
        v.setPhoto(rs.getString("photo"));
        v.setStatut(StatutVehicule.depuisCode(rs.getString("statut")));
        if (avecCategorie) {
            v.setCategorieNom(rs.getString("categorie_nom"));
        }
        return v;
    }
}