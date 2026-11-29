
package ma.rentflow.web.commande;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Categorie;
import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutVehicule;

public class VehiculeEditCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        if ("GET".equalsIgnoreCase(req.getMethod())) {

            Integer id = CommandSupport.lireEntier(req, "id");

            if (id == null || id <= 0) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return null;
            }

            Optional<Vehicule> resultat =
                    ApplicationContext.getVehiculeService().trouverParId(id);

            if (resultat.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return null;
            }

            preparerFormulaire(req, resultat.get());
            return "admin/vehicule-form";
        }

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Vehicule vehicule = new Vehicule();

        try {
            Integer id = CommandSupport.lireEntier(req, "id");
            Integer categorieId =
                    CommandSupport.lireEntier(req, "categorieId");

            if (id == null || id <= 0) {
                throw new BusinessException("Identifiant du véhicule invalide.");
            }

            if (categorieId == null || categorieId <= 0) {
                throw new BusinessException("Veuillez sélectionner une catégorie.");
            }

            String prix = CommandSupport.lireTexte(req, "prixJournalier");

            BigDecimal prixJournalier;

            try {
                prixJournalier = new BigDecimal(prix.replace(',', '.'));
            } catch (NumberFormatException | NullPointerException e) {
                throw new BusinessException("Le prix journalier est invalide.");
            }

            StatutVehicule statut = StatutVehicule.depuisCode(
                    CommandSupport.lireTexte(req, "statut"));

            if (statut == null) {
                throw new BusinessException("Veuillez sélectionner un statut valide.");
            }

            vehicule.setId(id);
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

            ApplicationContext.getVehiculeService().modifier(vehicule);

            CommandSupport.ajouterFlashSucces(
                    req, "Le véhicule a été modifié avec succès.");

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
