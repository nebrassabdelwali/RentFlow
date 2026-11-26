package ma.rentflow.web.commande.vehicule;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.model.Vehicule;
import ma.rentflow.service.VehiculeService;
import ma.rentflow.util.VehiculeModuleFactory;
import ma.rentflow.web.commande.Command;

public class VehiculeListCommand implements Command {

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        VehiculeService service =
                VehiculeModuleFactory.createService();

        String motCle = request.getParameter("recherche");
        String categorie = request.getParameter("categorieId");

        List<Vehicule> vehicules;

        if (categorie != null && !categorie.isBlank()) {

            int categorieId = Integer.parseInt(categorie);
            vehicules = service.filtrerParCategorie(categorieId);

        } else if (motCle != null && !motCle.isBlank()) {

            vehicules = service.rechercherVehicules(motCle);

        } else {

            vehicules = service.listerVehicules();
        }

        request.setAttribute("vehicules", vehicules);
        request.setAttribute("recherche", motCle);
        request.setAttribute("categorieId", categorie);

        request.getRequestDispatcher(
            "/WEB-INF/vues/vehicules/liste.jsp"
        ).forward(request, response);
    }
}