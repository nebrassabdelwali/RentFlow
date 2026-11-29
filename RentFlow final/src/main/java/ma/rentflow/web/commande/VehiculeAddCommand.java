
package ma.rentflow.web.commande;

import java.math.BigDecimal;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Categorie;
import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutVehicule;

public class VehiculeAddCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            preparerFormulaire(req, new Vehicule());
            return "admin/vehicule-form";
        }

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Vehicule vehicule = new Vehicule();

        try {
            Integer categorieId =
                    CommandSupport.lireEntier(req, "categorieId");

            if (categorieId == null || categorieId <= 0) {
                throw new BusinessException("Veuillez sélectionner une catégorie.");
            }

            String prix = CommandSupport.lireTexte(req, "prixJournalier");

            BigDecimal prixJournalier;

            try {
                prixJournalier = new BigDecimal(
                        prix.replace(',', '.'));
            } catch (NumberFormatException | NullPointerException e) {
                throw new BusinessException("Le prix journalier est invalide.");
            }

            String statutParam =
                    CommandSupport.lireTexte(req, "statut");

            StatutVehicule statut =
                    StatutVehicule.depuisCode(statutParam);

            if (statut == null) {
                throw new BusinessException("Veuillez sélectionner un statut valide.");
            }

            vehicule.setCategorieId(categorieId);
            vehicule.setMarque(CommandSupport.lireTexte(req, "marque"));
            vehicule.setModele(CommandSupport.lireTexte(req, "modele"));
            vehicule.setImmatriculation(
                    CommandSupport.lireTexte(req, "immatriculation"));
            vehicule.setPrixJournalier(prixJournalier);
            vehicule.setDescription(
                    CommandSupport.lireTexte(req, "description"));
            vehicule.setPhoto(CommandSupport.lireTexte(req, "photo"));
            vehicule.setStatut(statut);

            ApplicationContext.getVehiculeService().creer(vehicule);

            CommandSupport.ajouterFlashSucces(
                    req, "Le véhicule a été ajouté avec succès.");

            return "redirect:/app/vehicules";

        } catch (BusinessException e) {

            req.setAttribute("erreurs", e.getErreurs());
            preparerFormulaire(req, vehicule);

            return "admin/vehicule-form";
        }
    }

    private void preparerFormulaire(
            HttpServletRequest req, Vehicule vehicule) {

        List<Categorie> categories =
                ApplicationContext.getCategorieService().lister();

        req.setAttribute("vehicule", vehicule);
        req.setAttribute("categories", categories);
        req.setAttribute("statutsVehicule", StatutVehicule.values());
    }
}
