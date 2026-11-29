
package ma.rentflow.configuration;

import ma.rentflow.dao.implementation.LocationDAOImpl;
import ma.rentflow.dao.implementation.PaiementDAOImpl;

import ma.rentflow.service.implementation.CategorieServiceImpl;
import ma.rentflow.service.implementation.ClientServiceImpl;
import ma.rentflow.service.implementation.DashboardServiceImpl;
import ma.rentflow.service.implementation.LocationServiceImpl;
import ma.rentflow.service.implementation.PaiementServiceImpl;
import ma.rentflow.service.implementation.UtilisateurServiceImpl;
import ma.rentflow.service.implementation.VehiculeServiceImpl;

import ma.rentflow.service.interfaces.CategorieService;
import ma.rentflow.service.interfaces.ClientService;
import ma.rentflow.service.interfaces.DashboardService;
import ma.rentflow.service.interfaces.LocationService;
import ma.rentflow.service.interfaces.PaiementService;
import ma.rentflow.service.interfaces.UtilisateurService;
import ma.rentflow.service.interfaces.VehiculeService;

public final class ApplicationContext {

    private static final VehiculeService vehiculeService =
            new VehiculeServiceImpl();

    private static final ClientService clientService =
            new ClientServiceImpl();

    private static final CategorieService categorieService =
            new CategorieServiceImpl();

    private static final LocationService locationService =
            new LocationServiceImpl();

    private static final UtilisateurService utilisateurService =
            new UtilisateurServiceImpl();

    private static final DashboardService dashboardService =
            new DashboardServiceImpl();

    private static final PaiementService paiementService =
            new PaiementServiceImpl(
                    new PaiementDAOImpl(),
                    new LocationDAOImpl()
            );

    private ApplicationContext() {
    }

    public static VehiculeService getVehiculeService() {
        return vehiculeService;
    }

    public static ClientService getClientService() {
        return clientService;
    }

    public static CategorieService getCategorieService() {
        return categorieService;
    }

    public static LocationService getLocationService() {
        return locationService;
    }

    public static UtilisateurService getUtilisateurService() {
        return utilisateurService;
    }

    public static DashboardService getDashboardService() {
        return dashboardService;
    }

    public static PaiementService getPaiementService() {
        return paiementService;
    }

    public static void initialiser() {
        getVehiculeService();
        getClientService();
        getCategorieService();
        getLocationService();
        getUtilisateurService();
        getDashboardService();
        getPaiementService();
    }
}
