
package ma.rentflow.web.commande;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.enumeration.StatutLocation;

public class LocationListCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        String motCle = CommandSupport.lireTexte(req, "motCle");
        String statutParam = CommandSupport.lireTexte(req, "statut");

        StatutLocation statut = null;

        if (statutParam != null && !statutParam.isBlank()) {
            statut = StatutLocation.depuisCode(statutParam);

            if (statut == null) {
                req.setAttribute("erreur", "Statut de location invalide.");
                statutParam = "";
            }
        }

        List<Location> locations =
                ApplicationContext.getLocationService()
                        .rechercher(statut, motCle);

        req.setAttribute("locations", locations);
        req.setAttribute("statutsLocation", StatutLocation.values());
        req.setAttribute("motCle", motCle);
        req.setAttribute("statut", statutParam);

        return "admin/locations";
    }
}
