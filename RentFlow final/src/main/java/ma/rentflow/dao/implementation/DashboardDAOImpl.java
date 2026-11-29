package ma.rentflow.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.dao.interfaces.DashboardDAO;
import ma.rentflow.exception.DataAccessException;
import ma.rentflow.modele.DashboardStats;
import ma.rentflow.modele.enumeration.StatutLocation;
import ma.rentflow.modele.enumeration.StatutPaiement;
import ma.rentflow.modele.enumeration.StatutVehicule;

/** Implémentation JDBC de DashboardDAO. */
public class DashboardDAOImpl implements DashboardDAO {

    @Override
    public DashboardStats chargerStatistiquesAdmin() {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM vehicules) AS nb_vehicules, "
                + "(SELECT COUNT(*) FROM vehicules WHERE statut = ?) AS nb_disponibles, "
                + "(SELECT COUNT(*) FROM clients) AS nb_clients, "
                + "(SELECT COUNT(*) FROM locations) AS nb_locations, "
                + "(SELECT COUNT(*) FROM locations WHERE statut = ?) AS nb_en_attente, "
                + "(SELECT COUNT(*) FROM locations WHERE statut = ?) AS nb_confirmees, "
                + "(SELECT COALESCE(SUM(montant), 0) FROM paiements WHERE statut = ?) AS revenus, "
                + "(SELECT COUNT(*) FROM locations WHERE DATE(date_creation) = ?) AS nouvelles_locations, "
                + "(SELECT COUNT(*) FROM locations WHERE date_debut = ? AND statut = ?) AS departs, "
                + "(SELECT COUNT(*) FROM locations WHERE date_fin = ? AND statut IN (?, ?)) AS retours, "
                + "(SELECT COUNT(*) FROM paiements WHERE DATE(date_paiement) = ? AND statut = ?) AS paiements_jour, "
                + "(SELECT COALESCE(SUM(montant), 0) FROM paiements WHERE DATE(date_paiement) = ? AND statut = ?) AS revenus_jour, "
                + "(SELECT COUNT(*) FROM vehicules WHERE statut = ?) AS maintenance, "
                + "(SELECT COUNT(*) FROM clients c JOIN utilisateurs u ON u.id=c.utilisateur_id WHERE DATE(u.date_creation) = ?) AS nouveaux_clients, "
                + "(SELECT COALESCE(SUM(montant),0) FROM paiements WHERE DATE_FORMAT(date_paiement,'%Y-%m') = DATE_FORMAT(?,'%Y-%m') AND statut = ?) AS revenus_mois";

        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            LocalDate today = LocalDate.now(ZoneId.of("Africa/Casablanca"));
            Date todaySql = Date.valueOf(today);
            DaoSupport.lier(ps, Arrays.asList(
                    StatutVehicule.DISPONIBLE.getCode(),
                    StatutLocation.EN_ATTENTE.getCode(),
                    StatutLocation.CONFIRMEE.getCode(),
                    StatutPaiement.VALIDE.getCode(),
                    todaySql,
                    todaySql, StatutLocation.CONFIRMEE.getCode(),
                    todaySql, StatutLocation.CONFIRMEE.getCode(), StatutLocation.TERMINEE.getCode(),
                    todaySql, StatutPaiement.VALIDE.getCode(),
                    todaySql, StatutPaiement.VALIDE.getCode(),
                    StatutVehicule.EN_MAINTENANCE.getCode(),
                    todaySql,
                    todaySql, StatutPaiement.VALIDE.getCode()));
            try (ResultSet rs = ps.executeQuery()) {
                DashboardStats stats = new DashboardStats();
                if (rs.next()) {
                    stats.setNombreVehicules(rs.getInt("nb_vehicules"));
                    stats.setVehiculesDisponibles(rs.getInt("nb_disponibles"));
                    stats.setNombreClients(rs.getInt("nb_clients"));
                    stats.setNombreLocations(rs.getInt("nb_locations"));
                    stats.setLocationsEnAttente(rs.getInt("nb_en_attente"));
                    stats.setLocationsConfirmees(rs.getInt("nb_confirmees"));
                    stats.setRevenus(rs.getBigDecimal("revenus"));
                    stats.setNouvellesLocationsAujourdhui(rs.getInt("nouvelles_locations"));
                    stats.setDepartsAujourdhui(rs.getInt("departs"));
                    stats.setRetoursAujourdhui(rs.getInt("retours"));
                    stats.setNombrePaiementsAujourdhui(rs.getInt("paiements_jour"));
                    stats.setRevenusAujourdhui(rs.getBigDecimal("revenus_jour"));
                    stats.setVehiculesEnMaintenance(rs.getInt("maintenance"));
                    stats.setNouveauxClientsAujourdhui(rs.getInt("nouveaux_clients"));
                    stats.setRevenusMois(rs.getBigDecimal("revenus_mois"));
                }
                List<Map<String, Object>> revenusMensuels = new ArrayList<>();
                String graphiqueSql = "SELECT DATE_FORMAT(date_paiement,'%b %Y') AS mois, COALESCE(SUM(montant),0) AS total "
                        + "FROM paiements WHERE statut = ? AND date_paiement >= DATE_SUB(CURDATE(), INTERVAL 5 MONTH) "
                        + "GROUP BY YEAR(date_paiement), MONTH(date_paiement), DATE_FORMAT(date_paiement,'%b %Y') ORDER BY YEAR(date_paiement), MONTH(date_paiement)";
                try (PreparedStatement graph = connexion.prepareStatement(graphiqueSql)) {
                    graph.setString(1, StatutPaiement.VALIDE.getCode());
                    try (ResultSet gr = graph.executeQuery()) {
                        while (gr.next()) {
                            Map<String, Object> point = new LinkedHashMap<>();
                            point.put("mois", gr.getString("mois"));
                            point.put("total", gr.getBigDecimal("total"));
                            revenusMensuels.add(point);
                        }
                    }
                }
                stats.setRevenusMensuels(revenusMensuels);
                return stats;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du calcul des statistiques administrateur.", e);
        }
    }

    @Override
    public DashboardStats chargerStatistiquesClient(int clientId) {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM locations WHERE client_id = ?) AS nb_locations, "
                + "(SELECT COUNT(*) FROM locations WHERE client_id = ? AND statut = ?) AS nb_en_attente, "
                + "(SELECT COUNT(*) FROM locations WHERE client_id = ? AND statut = ?) AS nb_confirmees, "
                + "(SELECT COALESCE(SUM(p.montant), 0) FROM paiements p "
                + "JOIN locations l ON l.id = p.location_id "
                + "WHERE l.client_id = ? AND p.statut = ?) AS revenus";

        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            DaoSupport.lier(ps, Arrays.asList(
                    clientId,
                    clientId, StatutLocation.EN_ATTENTE.getCode(),
                    clientId, StatutLocation.CONFIRMEE.getCode(),
                    clientId, StatutPaiement.VALIDE.getCode()));
            try (ResultSet rs = ps.executeQuery()) {
                DashboardStats stats = new DashboardStats();
                if (rs.next()) {
                    stats.setNombreLocations(rs.getInt("nb_locations"));
                    stats.setLocationsEnAttente(rs.getInt("nb_en_attente"));
                    stats.setLocationsConfirmees(rs.getInt("nb_confirmees"));
                    stats.setRevenus(rs.getBigDecimal("revenus"));
                }
                return stats;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du calcul des statistiques du client.", e);
        }
    }
}