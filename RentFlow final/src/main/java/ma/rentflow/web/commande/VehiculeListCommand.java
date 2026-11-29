
package ma.rentflow.web.commande;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.Categorie;
import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutVehicule;

public class VehiculeListCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        String motCle = CommandSupport.lireTexte(req, "motCle");

        Integer categorieId =
                CommandSupport.lireEntier(req, "categorieId");

        String statutParam = CommandSupport.lireTexte(req, "statut");

        StatutVehicule statut = null;

        if (statutParam != null && !statutParam.isBlank()) {
            statut = StatutVehicule.depuisCode(statutParam);

            if (statut == null) {
                req.setAttribute("erreur", "Statut de véhicule invalide.");
            }
        }

        List<Vehicule> vehicules =
                ApplicationContext.getVehiculeService()
                        .rechercher(motCle, categorieId, statut);

        List<Categorie> categories =
                ApplicationContext.getCategorieService().lister();

        req.setAttribute("vehicules", vehicules);
        req.setAttribute("categories", categories);
        req.setAttribute("statutsVehicule", StatutVehicule.values());

        req.setAttribute("motCle", motCle);
        req.setAttribute("categorieId", categorieId);
        req.setAttribute("statut", statutParam);

        return "admin/vehicules";
    }
}
