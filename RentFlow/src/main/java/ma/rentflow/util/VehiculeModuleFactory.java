package ma.rentflow.util;

import ma.rentflow.dao.VehiculeDAOImpl;
import ma.rentflow.service.VehiculeService;
import ma.rentflow.service.VehiculeServiceImpl;

/** Point d'entree simple pour brancher le module dans le FrontController plus tard. */
public final class VehiculeModuleFactory {
    private VehiculeModuleFactory() { }

    public static VehiculeService createService() {
        return new VehiculeServiceImpl(new VehiculeDAOImpl(DBConnection.getConnection()));
    }
}
