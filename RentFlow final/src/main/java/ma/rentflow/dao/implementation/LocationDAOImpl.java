package ma.rentflow.dao.implementation;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.dao.interfaces.LocationDAO;
import ma.rentflow.exception.DataAccessException;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.enumeration.StatutLocation;
import ma.rentflow.modele.enumeration.StatutPaiement;

/** Implémentation JDBC de LocationDAO. */
public class LocationDAOImpl implements LocationDAO {

    private static final String COLONNES_BASE =
            "l.id, l.client_id, l.vehicule_id, l.date_debut, l.date_fin, l.prix_total, l.statut, l.date_creation";

    /**
     * Sélection avec jointures (client, véhicule) et montant payé.
     * Le PREMIER paramètre à fournir est le statut de paiement comptabilisé (VALIDE).
     * Réutilisée par DashboardRecentLocationDAOImpl.
     */
    static final String SELECT_AVEC_JOINTURES =
            "SELECT " + COLONNES_BASE + ", "
            + "CONCAT(c.prenom, ' ', c.nom) AS nom_client, "
            + "CONCAT(v.marque, ' ', v.modele) AS libelle_vehicule, "
            + "v.immatriculation AS immatriculation_vehicule, "
            + "COALESCE((SELECT SUM(p.montant) FROM paiements p "
            + "WHERE p.location_id = l.id AND p.statut = ?), 0) AS montant_paye "
            + "FROM locations l "
            + "JOIN clients c ON c.id = l.client_id "
            + "JOIN vehicules v ON v.id = l.vehicule_id ";

    @Override
    public List<Location> rechercher(StatutLocation statut, String motCle) {
        StringBuilder sql = new StringBuilder(SELECT_AVEC_JOINTURES).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        params.add(StatutPaiement.VALIDE.getCode());
        if (statut != null) {
            sql.append("AND l.statut = ? ");
            params.add(statut.getCode());
        }
        if (!DaoSupport.estVide(motCle)) {
            sql.append("AND (CONCAT(c.prenom, ' ', c.nom) LIKE ? OR CONCAT(c.nom, ' ', c.prenom) LIKE ? "
                    + "OR v.marque LIKE ? OR v.modele LIKE ? OR CONCAT(v.marque, ' ', v.modele) LIKE ? "
                    + "OR v.immatriculation LIKE ?) ");
            String motif = DaoSupport.motifContient(motCle);
            for (int i = 0; i < 6; i++) {
                params.add(motif);
            }
        }
        sql.append("ORDER BY l.date_creation DESC, l.id DESC");
        return lister(sql.toString(), params);
    }

    @Override
    public List<Location> findByClientId(int clientId) {
        String sql = SELECT_AVEC_JOINTURES + "WHERE l.client_id = ? ORDER BY l.date_debut DESC, l.id DESC";
        return lister(sql, List.of(StatutPaiement.VALIDE.getCode(), clientId));
    }

    @Override
    public Optional<Location> findById(int id) {
        List<Location> liste = lister(SELECT_AVEC_JOINTURES + "WHERE l.id = ?",
                List.of(StatutPaiement.VALIDE.getCode(), id));
        return liste.isEmpty() ? Optional.empty() : Optional.of(liste.get(0));
    }

    @Override
    public Optional<Location> findByIdForUpdate(Connection connexion, int id) {
        String sql = "SELECT " + COLONNES_BASE + " FROM locations l WHERE l.id = ? FOR UPDATE";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapBase(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du verrouillage de la location.", e);
        }
    }

    @Override
    public boolean existeChevauchement(Connection connexion, int vehiculeId, LocalDate debut, LocalDate fin,
            int excludeLocationId) {
        // Deux périodes [a, b[ et [c, d[ se chevauchent si et seulement si a < d ET b > c.
        String sql = "SELECT 1 FROM locations WHERE vehicule_id = ? AND statut <> ? "
                + "AND date_debut < ? AND date_fin > ? AND id <> ? LIMIT 1";
        return DaoSupport.existe(connexion, sql, vehiculeId, StatutLocation.ANNULEE.getCode(), fin, debut,
                excludeLocationId);
    }

    @Override
    public int insert(Connection connexion, Location location) {
        String sql = "INSERT INTO locations (client_id, vehicule_id, date_debut, date_fin, prix_total, statut) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, location.getClientId());
            ps.setInt(2, location.getVehiculeId());
            ps.setObject(3, location.getDateDebut());
            ps.setObject(4, location.getDateFin());
            ps.setBigDecimal(5, location.getPrixTotal());
            ps.setString(6, location.getStatut().getCode());
            ps.executeUpdate();
            return DaoSupport.cleGeneree(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de l'ajout de la location.", e);
        }
    }

    @Override
    public boolean update(Connection connexion, Location location) {
        String sql = "UPDATE locations SET client_id = ?, vehicule_id = ?, date_debut = ?, date_fin = ?, "
                + "prix_total = ?, statut = ? WHERE id = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, location.getClientId());
            ps.setInt(2, location.getVehiculeId());
            ps.setObject(3, location.getDateDebut());
            ps.setObject(4, location.getDateFin());
            ps.setBigDecimal(5, location.getPrixTotal());
            ps.setString(6, location.getStatut().getCode());
            ps.setInt(7, location.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la modification de la location.", e);
        }
    }

    @Override
    public boolean updateStatut(int id, StatutLocation statut) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement("UPDATE locations SET statut = ? WHERE id = ?")) {
            ps.setString(1, statut.getCode());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du changement de statut de la location.", e);
        }
    }

    @Override
    public int countByVehicule(int vehiculeId) {
        return DaoSupport.compter("SELECT COUNT(*) FROM locations WHERE vehicule_id = ?", vehiculeId);
    }

    @Override
    public int countByClient(int clientId) {
        return DaoSupport.compter("SELECT COUNT(*) FROM locations WHERE client_id = ?", clientId);
    }

    private List<Location> lister(String sql, List<Object> params) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            DaoSupport.lier(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<Location> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(mapAvecJointures(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture des locations.", e);
        }
    }

    /** Colonnes de la table locations uniquement. */
    static Location mapBase(ResultSet rs) throws SQLException {
        Location l = new Location();
        l.setId(rs.getInt("id"));
        l.setClientId(rs.getInt("client_id"));
        l.setVehiculeId(rs.getInt("vehicule_id"));
        l.setDateDebut(rs.getObject("date_debut", LocalDate.class));
        l.setDateFin(rs.getObject("date_fin", LocalDate.class));
        l.setPrixTotal(rs.getBigDecimal("prix_total"));
        l.setStatut(StatutLocation.depuisCode(rs.getString("statut")));
        l.setDateCreation(rs.getObject("date_creation", LocalDateTime.class));
        return l;
    }

    /** Colonnes de base + champs d'affichage issus de SELECT_AVEC_JOINTURES. */
    static Location mapAvecJointures(ResultSet rs) throws SQLException {
        Location l = mapBase(rs);
        l.setNomClient(rs.getString("nom_client"));
        l.setLibelleVehicule(rs.getString("libelle_vehicule"));
        l.setImmatriculationVehicule(rs.getString("immatriculation_vehicule"));
        BigDecimal paye = rs.getBigDecimal("montant_paye");
        l.setMontantPaye(paye);
        return l;
    }
}