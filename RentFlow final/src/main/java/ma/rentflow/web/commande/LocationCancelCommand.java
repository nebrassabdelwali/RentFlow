
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;

public class LocationCancelCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        if (!CommandSupport.exigerPost(req, resp)) {
            return null;
        }

        Integer id = CommandSupport.lireEntier(req, "id");

        if (id == null || id <= 0) {
            CommandSupport.ajouterFlashErreur(
                    req, "Identifiant de location invalide.");

            return "redirect:/app/locations";
        }

        try {
            Integer vehiculeId = vehiculeDeLocation(id);
            ApplicationContext.getLocationService().annuler(id);
            if (vehiculeId != null) ma.rentflow.util.WaitlistNotificationUtil.notifyFirst(vehiculeId);

            CommandSupport.ajouterFlashSucces(
                    req, "La location a été annulée avec succès.");

        } catch (BusinessException e) {

            CommandSupport.ajouterFlashErreur(req, e.getMessage());
        }

        return "redirect:/app/locations";
    }
    private Integer vehiculeDeLocation(int id) {
        try (java.sql.Connection c = ma.rentflow.configuration.DatabaseConnection.getConnection();
             java.sql.PreparedStatement p = c.prepareStatement("SELECT vehicule_id FROM locations WHERE id=?")) {
            p.setInt(1, id); try (java.sql.ResultSet rs = p.executeQuery()) { return rs.next() ? rs.getInt(1) : null; }
        } catch (Exception e) { return null; }
    }
}
