
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Utilisateur;

public class ClientLocationCancelCommand implements Command {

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

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Integer clientId = CommandSupport.clientIdCourant(req);
        Integer locationId = CommandSupport.lireEntier(req, "id");

        if (clientId == null || clientId <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req,
                    "Votre session client est invalide. Veuillez vous reconnecter.");

            return "redirect:/app/login";
        }

        if (locationId == null || locationId <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req, "Identifiant de location invalide.");

            return "redirect:/app/client/locations";
        }

        try {
            Integer vehiculeId = vehiculeDeLocation(locationId);
            ApplicationContext.getLocationService()
                    .annulerParClient(locationId, clientId);
            if (vehiculeId != null) ma.rentflow.util.WaitlistNotificationUtil.notifyFirst(vehiculeId);

            CommandSupport.ajouterFlashSucces(
                    req, "Votre réservation a été annulée.");

        } catch (BusinessException e) {

            CommandSupport.ajouterFlashErreur(
                    req, e.getMessage());
        }

        return "redirect:/app/client/locations";
    }
    private Integer vehiculeDeLocation(int id) {
        try (java.sql.Connection c = ma.rentflow.configuration.DatabaseConnection.getConnection();
             java.sql.PreparedStatement p = c.prepareStatement("SELECT vehicule_id FROM locations WHERE id=?")) {
            p.setInt(1, id); try (java.sql.ResultSet rs = p.executeQuery()) { return rs.next() ? rs.getInt(1) : null; }
        } catch (Exception e) { return null; }
    }
}
