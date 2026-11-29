package ma.rentflow.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import ma.rentflow.configuration.DatabaseConnection;

/** Notifie le premier client en attente lorsqu'une location libère un véhicule. */
public final class WaitlistNotificationUtil {
    private WaitlistNotificationUtil() {}
    public static void notifyFirst(int vehicleId) {
        int waitId = 0, userId = 0;
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT a.id,cl.utilisateur_id FROM liste_attente a JOIN clients cl ON cl.id=a.client_id " +
                        "WHERE a.vehicule_id=? AND a.statut='EN_ATTENTE' ORDER BY a.date_creation,a.id LIMIT 1 FOR UPDATE")) {
                    p.setInt(1, vehicleId);
                    try (ResultSet rs = p.executeQuery()) {
                        if (rs.next()) { waitId = rs.getInt(1); userId = rs.getInt(2); }
                    }
                }
                if (waitId > 0) try (PreparedStatement p = c.prepareStatement(
                        "UPDATE liste_attente SET statut='NOTIFIE',notifie_le=NOW() WHERE id=? AND statut='EN_ATTENTE'")) {
                    p.setInt(1, waitId); p.executeUpdate();
                }
                c.commit();
            } catch (Exception e) { c.rollback(); throw e; }
            finally { c.setAutoCommit(true); }
        } catch (Exception e) {
            java.util.logging.Logger.getLogger(WaitlistNotificationUtil.class.getName()).warning("Liste d'attente: " + e.getMessage());
            return;
        }
        if (userId > 0) NotificationUtil.notifyUser(userId, "Un véhicule est disponible", "Un véhicule pour lequel vous êtes en liste d'attente vient de se libérer. Connectez-vous pour vérifier les dates et réserver.", "LISTE_ATTENTE", "/app/client/catalogue");
    }
}
