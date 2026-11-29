package ma.rentflow.web.commande;

import java.math.BigDecimal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.DashboardStats;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.interfaces.DashboardService;

public class DashboardCommand implements Command {

    @Override
    public String execute(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        Utilisateur utilisateur = CommandSupport.utilisateurCourant(request);

        if (utilisateur == null) {
            return "redirect:/app/login";
        }

        if (!utilisateur.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        try {
            DashboardService service = ApplicationContext.getDashboardService();
            DashboardStats stats = service.chargerPourAdmin();

            if (stats == null) {
                stats = new DashboardStats();
            }

            request.setAttribute("stats", stats);
            request.setAttribute("revenusMensuels", stats.getRevenusMensuels());
            request.setAttribute("nombreVehicules", stats.getNombreVehicules());
            request.setAttribute("vehiculesDisponibles", stats.getVehiculesDisponibles());
            request.setAttribute("nombreClients", stats.getNombreClients());
            request.setAttribute("nombreLocations", stats.getNombreLocations());
            request.setAttribute("locationsEnAttente", stats.getLocationsEnAttente());
            request.setAttribute("locationsConfirmees", stats.getLocationsConfirmees());
            request.setAttribute("revenus",
                    stats.getRevenus() == null ? BigDecimal.ZERO : stats.getRevenus());
            request.setAttribute("locationsRecentes", stats.getLocationsRecentes());
            request.setAttribute("nouvellesLocationsAujourdhui", stats.getNouvellesLocationsAujourdhui());
            request.setAttribute("departsAujourdhui", stats.getDepartsAujourdhui());
            request.setAttribute("retoursAujourdhui", stats.getRetoursAujourdhui());
            request.setAttribute("nombrePaiementsAujourdhui", stats.getNombrePaiementsAujourdhui());
            request.setAttribute("revenusAujourdhui", stats.getRevenusAujourdhui());
            request.setAttribute("revenusMois", stats.getRevenusMois());
            request.setAttribute("vehiculesEnMaintenance", stats.getVehiculesEnMaintenance());
            request.setAttribute("nouveauxClientsAujourdhui", stats.getNouveauxClientsAujourdhui());

            return "admin/dashboard";

        } catch (RuntimeException e) {
            request.getServletContext().log(
                    "Erreur lors du chargement du tableau de bord RentFlow.", e);

            CommandSupport.ajouterFlashErreur(
                    request, "Impossible de charger les statistiques.");

            request.setAttribute("nombreVehicules", 0);
            request.setAttribute("vehiculesDisponibles", 0);
            request.setAttribute("nombreClients", 0);
            request.setAttribute("nombreLocations", 0);
            request.setAttribute("locationsEnAttente", 0);
            request.setAttribute("locationsConfirmees", 0);
            request.setAttribute("revenus", BigDecimal.ZERO);
            request.setAttribute("revenusMensuels", java.util.Collections.emptyList());
            request.setAttribute("locationsRecentes", java.util.Collections.emptyList());
            request.setAttribute("nouvellesLocationsAujourdhui", 0);
            request.setAttribute("departsAujourdhui", 0);
            request.setAttribute("retoursAujourdhui", 0);
            request.setAttribute("nombrePaiementsAujourdhui", 0);
            request.setAttribute("revenusAujourdhui", BigDecimal.ZERO);
            request.setAttribute("revenusMois", BigDecimal.ZERO);
            request.setAttribute("vehiculesEnMaintenance", 0);
            request.setAttribute("nouveauxClientsAujourdhui", 0);

            return "admin/dashboard";
        }
    }
}
