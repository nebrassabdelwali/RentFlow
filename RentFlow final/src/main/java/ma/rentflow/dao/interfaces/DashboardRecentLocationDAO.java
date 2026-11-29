package ma.rentflow.dao.interfaces;

import java.util.List;

import ma.rentflow.modele.Location;

/** Locations récentes affichées sur les tableaux de bord. */
public interface DashboardRecentLocationDAO {

    /** Les `limite` dernières locations créées, tous clients confondus (administrateur). */
    List<Location> findRecentes(int limite);

    /** Les `limite` dernières locations créées par un client. */
    List<Location> findRecentesParClient(int clientId, int limite);
}