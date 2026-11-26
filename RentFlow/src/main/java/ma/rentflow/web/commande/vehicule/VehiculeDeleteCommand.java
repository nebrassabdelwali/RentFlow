package ma.rentflow.web.commande.vehicule;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.service.VehiculeService;
import ma.rentflow.util.VehiculeModuleFactory;
import ma.rentflow.web.commande.Command;

public class VehiculeDeleteCommand implements Command {

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        int id = Integer.parseInt(request.getParameter("id"));

        VehiculeService service =
                VehiculeModuleFactory.createService();

        boolean resultat = service.supprimerVehicule(id);

        if (resultat) {
            response.sendRedirect(
                request.getContextPath() + "/app/vehicules"
            );
        } else {
            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur lors de la suppression du véhicule."
            );
        }
    }
}