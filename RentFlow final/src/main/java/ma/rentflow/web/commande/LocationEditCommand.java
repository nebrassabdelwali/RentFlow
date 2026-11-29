
package ma.rentflow.web.commande;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutLocation;

public class LocationEditCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        if ("GET".equalsIgnoreCase(req.getMethod())) {

            Integer id = CommandSupport.lireEntier(req, "id");

            if (id == null || id <= 0) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return null;
            }

            Optional<Location> resultat =
                    ApplicationContext.getLocationService().trouverParId(id);

            if (resultat.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return null;
            }

            preparerFormulaire(req, resultat.get());
            return "admin/location-form";
        }

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Location location = new Location();

        try {
            Integer id = CommandSupport.lireEntier(req, "id");
            Integer clientId = CommandSupport.lireEntier(req, "clientId");
            Integer vehiculeId = CommandSupport.lireEntier(req, "vehiculeId");

            if (id == null || id <= 0) {
                throw new BusinessException("Identifiant de location invalide.");
            }

            if (clientId == null || clientId <= 0) {
                throw new BusinessException("Veuillez sélectionner un client valide.");
            }

            if (vehiculeId == null || vehiculeId <= 0) {
                throw new BusinessException("Veuillez sélectionner un véhicule valide.");
            }

            LocalDate dateDebut;
            LocalDate dateFin;

            try {
                dateDebut = LocalDate.parse(
                        CommandSupport.lireTexte(req, "dateDebut"));

                dateFin = LocalDate.parse(
                        CommandSupport.lireTexte(req, "dateFin"));

            } catch (DateTimeParseException | NullPointerException e) {
                throw new BusinessException("Veuillez saisir des dates valides.");
            }

            StatutLocation statut = StatutLocation.depuisCode(
                    CommandSupport.lireTexte(req, "statut"));

            if (statut == null ||
                    (statut != StatutLocation.EN_ATTENTE
                    && statut != StatutLocation.CONFIRMEE
                    && statut != StatutLocation.TERMINEE)) {
                throw new BusinessException("Statut de modification invalide.");
            }

            location.setId(id);
            location.setClientId(clientId);
            location.setVehiculeId(vehiculeId);
            location.setDateDebut(dateDebut);
            location.setDateFin(dateFin);
            location.setStatut(statut);

            ApplicationContext.getLocationService().modifier(location);

            CommandSupport.ajouterFlashSucces(
                    req, "La location a été modifiée avec succès.");

            return "redirect:/app/locations";

        } catch (BusinessException e) {

            req.setAttribute("erreur", e.getMessage());
            preparerFormulaire(req, location);

            return "admin/location-form";
        }
    }

    private void preparerFormulaire(
            HttpServletRequest req, Location location) {

        List<Client> clients =
                ApplicationContext.getClientService().rechercher(null);

        List<Vehicule> vehicules =
                ApplicationContext.getVehiculeService()
                        .rechercher(null, null, null);

        req.setAttribute("location", location);
        req.setAttribute("clients", clients);
        req.setAttribute("vehicules", vehicules);
        req.setAttribute("statutsLocation",
                new StatutLocation[] {
                    StatutLocation.EN_ATTENTE,
                    StatutLocation.CONFIRMEE,
                    StatutLocation.TERMINEE
                });
    }
}
