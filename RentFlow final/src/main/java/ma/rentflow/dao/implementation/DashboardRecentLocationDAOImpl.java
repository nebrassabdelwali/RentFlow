package ma.rentflow.dao.implementation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.dao.interfaces.DashboardRecentLocationDAO;
import ma.rentflow.exception.DataAccessException;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.enumeration.StatutPaiement;

/** Implémentation JDBC de DashboardRecentLocationDAO. */
public class DashboardRecentLocationDAOImpl implements DashboardRecentLocationDAO {

    private static final String ORDRE_LIMITE = "ORDER BY l.date_creation DESC, l.id DESC LIMIT ?";

    @Override
    public List<Location> findRecentes(int limite) {
        String sql = LocationDAOImpl.SELECT_AVEC_JOINTURES + ORDRE_LIMITE;
        return lister(sql, List.of(StatutPaiement.VALIDE.getCode(), limite));
    }

    @Override
    public List<Location> findRecentesParClient(int clientId, int limite) {
        String sql = LocationDAOImpl.SELECT_AVEC_JOINTURES + "WHERE l.client_id = ? " + ORDRE_LIMITE;
        return lister(sql, List.of(StatutPaiement.VALIDE.getCode(), clientId, limite));
    }

    private List<Location> lister(String sql, List<Object> params) {
        try (Connection connexion = DatabaseConnection.getConnection();
                PreparedStatement ps = connexion.prepareStatement(sql)) {
            DaoSupport.lier(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<Location> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(LocationDAOImpl.mapAvecJointures(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture des locations récentes.", e);
        }
    }
}