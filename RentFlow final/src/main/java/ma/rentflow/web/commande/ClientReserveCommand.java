
package ma.rentflow.web.commande;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Utilisateur;

public class ClientReserveCommand implements Command {

    @Override
    public String execute(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Utilisateur utilisateur =
                CommandSupport.utilisateurCourant(req);

        if (utilisateur == null) {
            CommandSupport.ajouterFlashErreur(
                    req, "Veuillez vous reconnecter.");

            return "redirect:/app/login";
        }

        if (!utilisateur.isClient()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            Integer choisi = CommandSupport.lireEntier(req, "vehiculeId");
            req.setAttribute("vehiculeIdChoisi", choisi);
            req.setAttribute("vehicules",
                    ApplicationContext.getVehiculeService()
                            .listerCatalogue(null, null, null, null));
            req.setAttribute("debut", CommandSupport.lireTexte(req, "debut"));
            req.setAttribute("fin", CommandSupport.lireTexte(req, "fin"));
            return "client/reservation-form";
        }

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Integer clientId = CommandSupport.clientIdCourant(req);
        Integer vehiculeId =
                CommandSupport.lireEntier(req, "vehiculeId");

        if (clientId == null || clientId <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req,
                    "Votre session client est invalide. Veuillez vous reconnecter.");

            return "redirect:/app/login";
        }

        if (vehiculeId == null || vehiculeId <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req, "Véhicule invalide.");

            return "redirect:/app/client/catalogue";
        }

        try {
            String dateDebut =
                    CommandSupport.lireTexte(req, "dateDebut");

            String dateFin =
                    CommandSupport.lireTexte(req, "dateFin");

            if (dateDebut.isEmpty() || dateFin.isEmpty()) {
                throw new DateTimeParseException(
                        "Date manquante", "", 0);
            }

            LocalDate debut = LocalDate.parse(dateDebut);
            LocalDate fin = LocalDate.parse(dateFin);

            int locationId = ApplicationContext.getLocationService().reserver(
                    clientId,
                    vehiculeId,
                    debut,
                    fin
            );
            ma.rentflow.util.NotificationUtil.notifyRole("ADMIN", "Nouvelle réservation",
                    "Une nouvelle demande de réservation (#" + locationId + ") attend votre traitement.",
                    "RESERVATION", "/app/locations");
            ma.rentflow.util.NotificationUtil.notifyUser(utilisateur.getId(), "Demande enregistrée",
                    "Votre demande de réservation (#" + locationId + ") a bien été enregistrée.",
                    "RESERVATION", "/app/client/locations");

            CommandSupport.ajouterFlashSucces(
                    req,
                    "Votre demande de réservation a été enregistrée.");

            return "redirect:/app/client/locations";

        } catch (DateTimeParseException e) {

            CommandSupport.ajouterFlashErreur(
                    req, "Veuillez saisir des dates valides.");

        } catch (BusinessException e) {

            CommandSupport.ajouterFlashErreur(
                    req, e.getMessage());
        }

        return "redirect:/app/client/catalogue";
    }
}
