package ma.rentflow.service.implementation;

import java.util.Objects;

import ma.rentflow.dao.implementation.DashboardDAOImpl;
import ma.rentflow.dao.implementation.DashboardRecentLocationDAOImpl;
import ma.rentflow.dao.interfaces.DashboardDAO;
import ma.rentflow.dao.interfaces.DashboardRecentLocationDAO;
import ma.rentflow.modele.DashboardStats;
import ma.rentflow.service.interfaces.DashboardService;

/**
 * Assemble les statistiques SQL et les locations récentes des tableaux de bord.
 */
public class DashboardServiceImpl implements DashboardService {

    private static final int NOMBRE_LOCATIONS_RECENTES = 5;

    private final DashboardDAO dashboardDAO;
    private final DashboardRecentLocationDAO recentLocationDAO;

    public DashboardServiceImpl() {
        this(new DashboardDAOImpl(), new DashboardRecentLocationDAOImpl());
    }

    public DashboardServiceImpl(
            DashboardDAO dashboardDAO,
            DashboardRecentLocationDAO recentLocationDAO) {

        this.dashboardDAO = Objects.requireNonNull(
                dashboardDAO, "DashboardDAO ne peut pas être null.");
        this.recentLocationDAO = Objects.requireNonNull(
                recentLocationDAO, "DashboardRecentLocationDAO ne peut pas être null.");
    }

    @Override
    public DashboardStats chargerPourAdmin() {
        DashboardStats stats = dashboardDAO.chargerStatistiquesAdmin();

        if (stats == null) {
            stats = new DashboardStats();
        }

        stats.setLocationsRecentes(
                recentLocationDAO.findRecentes(NOMBRE_LOCATIONS_RECENTES));

        return stats;
    }

    @Override
    public DashboardStats chargerPourClient(int clientId) {
        if (clientId <= 0) {
            throw new IllegalArgumentException("Identifiant client invalide.");
        }

        DashboardStats stats = dashboardDAO.chargerStatistiquesClient(clientId);

        if (stats == null) {
            stats = new DashboardStats();
        }

        stats.setLocationsRecentes(
                recentLocationDAO.findRecentesParClient(
                        clientId, NOMBRE_LOCATIONS_RECENTES));

        return stats;
    }
}
