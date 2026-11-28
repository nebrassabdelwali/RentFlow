package ma.rentflow.web.commande.auth;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Role;
import ma.rentflow.service.DashboardService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.commande.Command;
import ma.rentflow.web.commande.Vue;

// GET /app/admin : tableau de bord de l'administrateur
public class DashboardCommand implements Command {

    private final DashboardService dashboardService =
            new DashboardService();

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        if (ControleAccesUtil.exigerRole(
                request, response, Role.ADMIN) == null) {
            return;
        }

        try {
            request.setAttribute("nombreClients",
                    dashboardService.obtenirNombreClients());
            request.setAttribute("nombreUtilisateurs",
                    dashboardService.obtenirNombreUtilisateurs());
            request.setAttribute("nombreAdmins",
                    dashboardService.obtenirNombreParRole(Role.ADMIN));
            request.setAttribute("nombreComptesClients",
                    dashboardService.obtenirNombreParRole(Role.CLIENT));
            request.setAttribute("comptesActifs",
                    dashboardService.obtenirNombreComptesActifs(true));
            request.setAttribute("comptesDesactives",
                    dashboardService.obtenirNombreComptesActifs(false));

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données.", e);
        }

        Vue.afficher(request, response, "/WEB-INF/vues/auth/admin.jsp");
    }
}
