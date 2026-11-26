
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.DashboardService;
import ma.rentflow.util.ControleAccesUtil;
import ma.rentflow.web.Commande;

public class DashboardCommande implements Commande {

    private final DashboardService dashboardService =
            new DashboardService();

    @Override
    public String executer(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        Utilisateur utilisateur =
                ControleAccesUtil.exigerRole(
                        request, response, Role.ADMIN);

        if (utilisateur == null) {
            return null;
        }

        int nombreClients =
                dashboardService.obtenirNombreClients();

        int nombreUtilisateurs =
                dashboardService.obtenirNombreUtilisateurs();
        int nombreAdmins =
                dashboardService.obtenirNombreParRole(Role.ADMIN);

        int nombreComptesClients =
                dashboardService.obtenirNombreParRole(Role.CLIENT);
        int comptesActifs =
                dashboardService.obtenirNombreComptesActifs(true);

        int comptesDesactives =
                dashboardService.obtenirNombreComptesActifs(false);

        request.setAttribute("comptesActifs", comptesActifs);
        request.setAttribute("comptesDesactives", comptesDesactives);
        request.setAttribute("nombreClients", nombreClients);
        request.setAttribute("nombreUtilisateurs", nombreUtilisateurs);
        request.setAttribute("nombreAdmins", nombreAdmins);
        request.setAttribute("nombreComptesClients", nombreComptesClients);
        return "/WEB-INF/vues/admin.jsp";
       
    }
    
}
