
package ma.rentflow.web.commande;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Paiement;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.modele.enumeration.MoyenPaiement;
import ma.rentflow.modele.enumeration.StatutPaiement;
import ma.rentflow.service.interfaces.LocationService;
import ma.rentflow.service.interfaces.PaiementService;
import ma.rentflow.util.ValidationUtil;

public class PaiementAddCommand implements Command {

    private final PaiementService paiementService;
    private final LocationService locationService;

    public PaiementAddCommand(
            PaiementService paiementService,
            LocationService locationService) {

        if (paiementService == null || locationService == null) {
            throw new IllegalArgumentException(
                    "Les services de paiement et de location sont obligatoires.");
        }

        this.paiementService = paiementService;
        this.locationService = locationService;
    }

    @Override
    public String execute(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Utilisateur utilisateur =
                CommandSupport.utilisateurCourant(req);

        if (utilisateur == null) {
            return "redirect:/app/login";
        }

        if (!utilisateur.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        String methode = req.getMethod();

        if ("GET".equalsIgnoreCase(methode)) {
            Paiement paiement = new Paiement();

            Integer locationId =
                    CommandSupport.lireEntier(req, "locationId");

            if (locationId != null && locationId > 0) {
                paiement.setLocationId(locationId);
            }

            return afficher(req, paiement, "", new ArrayList<>());
        }

        if (!"POST".equalsIgnoreCase(methode)) {
            resp.setHeader("Allow", "GET, POST");
            resp.sendError(
                    HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        Paiement paiement = new Paiement();
        List<String> erreurs = new ArrayList<>();

        Integer locationId =
                CommandSupport.lireEntier(req, "locationId");

        paiement.setLocationId(
                locationId == null ? 0 : locationId);

        paiement.setMontant(
                ValidationUtil.parseDecimal(
                        req.getParameter("montant")));

        paiement.setMoyen(
                MoyenPaiement.depuisCode(
                        CommandSupport.lireTexte(req, "moyen")));

        paiement.setStatut(
                StatutPaiement.depuisCode(
                        CommandSupport.lireTexte(req, "statut")));

        String dateTexte =
                CommandSupport.lireTexte(req, "datePaiement");

        if (!dateTexte.isEmpty()) {
            LocalDate date = ValidationUtil.parseDate(dateTexte);

            if (date == null) {
                erreurs.add("La date de paiement est invalide.");
            } else {
                paiement.setDatePaiement(date.atStartOfDay());
            }
        }

        if (erreurs.isEmpty()) {
            try {
                paiementService.enregistrer(paiement);

                CommandSupport.ajouterFlashSucces(
                        req, "Paiement enregistré avec succès.");

                return "redirect:/app/admin/paiements";

            } catch (BusinessException e) {
                erreurs.addAll(e.getErreurs());
            }
        }

        return afficher(req, paiement, dateTexte, erreurs);
    }

    private String afficher(
            HttpServletRequest req,
            Paiement paiement,
            String dateSaisie,
            List<String> erreurs) {

        req.setAttribute("paiement", paiement);
        req.setAttribute("datePaiementSaisie", dateSaisie);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
        }

        req.setAttribute(
                "locations", locationService.rechercher(null, null));

        req.setAttribute("moyens", MoyenPaiement.values());
        req.setAttribute("statuts", StatutPaiement.values());
        req.setAttribute("titrePage", "Enregistrer un paiement");
        req.setAttribute("menuActif", "paiements");

        return "admin/paiement-form";
    }
}
