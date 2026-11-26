
package ma.rentflow.service;

import java.sql.SQLException;

import ma.rentflow.dao.UtilisateurDAO;
import ma.rentflow.dao.UtilisateurDAOImpl;
import ma.rentflow.dao.ClientDAO;
import ma.rentflow.dao.ClientDAOImpl;
import ma.rentflow.modele.Role;

public class DashboardService {

    private final ClientDAO clientDAO;
    private final UtilisateurDAO utilisateurDAO;

    public DashboardService() {
        this.clientDAO = new ClientDAOImpl();
        this.utilisateurDAO = new UtilisateurDAOImpl();
    }

    public int obtenirNombreClients() throws SQLException {
        return clientDAO.compterClients();
    }

    public int obtenirNombreUtilisateurs() throws SQLException {
        return utilisateurDAO.compterUtilisateurs();
    }

    public int obtenirNombreParRole(Role role) throws SQLException {
        return utilisateurDAO.compterParRole(role);
    }

    public int obtenirNombreComptesActifs(boolean actif)
            throws SQLException {

        return utilisateurDAO.compterParEtat(actif);
    }
}
