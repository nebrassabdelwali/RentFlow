package ma.rentflow.dao.implementation;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.dao.interfaces.PaiementDAO;
import ma.rentflow.exception.DataAccessException;
import ma.rentflow.modele.Paiement;
import ma.rentflow.modele.enumeration.MoyenPaiement;
import ma.rentflow.modele.enumeration.StatutPaiement;

/** Implémentation JDBC de PaiementDAO. */
public class PaiementDAOImpl implements PaiementDAO {

    private static final String SELECT =
            "SELECT p.id, p.location_id, p.montant, p.date_paiement, p.moyen, p.statut, "
            + "CONCAT(c.prenom, ' ', c.nom) AS nom_client, "
            + "CONCAT(v.marque, ' ', v.modele) AS libelle_vehicule "
            + "FROM paiements p "
            + "JOIN locations l ON l.id = p.location_id "
            + "JOIN clients c ON c.id = l.client_id "
            + "JOIN vehicules v ON v.id = l.vehicule_id ";

    private static final String ORDRE = "ORDER BY p.date_paiement DESC, p.id DESC";

    @Override
    public List<Paiement> findAll() {
        return lister(SELECT + ORDRE, List.of());
    }

    @Override
    public List<Paiement> findByLocationId(int locationId) {
        return lister(SELECT + "WHERE p.location_id = ? " + ORDRE, List.of(locationId));
    }

    @Override
    public List<Paiement> findByClientId(int clientId) {
        return lister(SELECT + "WHERE l.client_id = ? " + ORDRE, List.of(clientId));
    }

    @Override
    public BigDecimal sommeValideParLocation(Connection connexion, int locationId) {
        String sql = "SELECT COALESCE(SUM(montant), 0) FROM paiements WHERE location_id = ? AND statut = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, locationId);
            ps.setString(2, StatutPaiement.VALIDE.getCode());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du calcul des paiements de la location.", e);
        }
    }

    @Override
    public int insert(Connection connexion, Paiement paiement) {
        String sql = "INSERT INTO paiements (location_id, montant, date_paiement, moyen, statut) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, paiement.getLocationId());
            ps.setBigDecimal(2, paiement.getMontant());
            LocalDateTime date = paiement.getDatePaiement() != null ? paiement.getDatePaiement()
                    : LocalDateTime.now();
            ps.setObject(3, date);
            ps.setString(4, paiement.getMoyen().getCode());
            ps.setString(5, paiement.getStatut().getCode());
            ps.executeUpdate();
            return DaoSupport.cleGeneree(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de l'enregistrement du paiement.", e);
        }
    }

    private List<Paiement> lister(String sql, List<Object> params) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            DaoSupport.lier(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<Paiement> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(map(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture des paiements.", e);
        }
    }

    private Paiement map(ResultSet rs) throws SQLException {
        Paiement p = new Paiement();
        p.setId(rs.getInt("id"));
        p.setLocationId(rs.getInt("location_id"));
        p.setMontant(rs.getBigDecimal("montant"));
        p.setDatePaiement(rs.getObject("date_paiement", LocalDateTime.class));
        p.setMoyen(MoyenPaiement.depuisCode(rs.getString("moyen")));
        p.setStatut(StatutPaiement.depuisCode(rs.getString("statut")));
        p.setNomClient(rs.getString("nom_client"));
        p.setLibelleVehicule(rs.getString("libelle_vehicule"));
        return p;
    }
}