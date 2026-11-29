package ma.rentflow.configuration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import ma.rentflow.util.WaitlistNotificationUtil;

/** Termine les locations échues et réveille la liste d'attente au plus tard dans les 5 minutes. */
public class WaitlistReleaseListener implements ServletContextListener {
    private ScheduledExecutorService scheduler;

    @Override public void contextInitialized(ServletContextEvent event) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "rentflow-waitlist-release");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleWithFixedDelay(this::releaseExpired, 1, 5, TimeUnit.MINUTES);
    }

    private void releaseExpired() {
        List<Integer> vehicles = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                List<int[]> expired = new ArrayList<>();
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT id,vehicule_id FROM locations WHERE statut='CONFIRMEE' AND date_fin<=CURRENT_DATE FOR UPDATE");
                     ResultSet rs = p.executeQuery()) {
                    while (rs.next()) expired.add(new int[]{rs.getInt("id"), rs.getInt("vehicule_id")});
                }
                try (PreparedStatement u = c.prepareStatement(
                        "UPDATE locations SET statut='TERMINEE' WHERE id=? AND statut='CONFIRMEE'")) {
                    for (int[] item : expired) {
                        u.setInt(1, item[0]);
                        if (u.executeUpdate() == 1) vehicles.add(item[1]);
                    }
                }
                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (Exception e) {
            eventLog("Impossible de traiter les retours échus", e);
            return;
        }
        for (Integer vehicle : vehicles) WaitlistNotificationUtil.notifyFirst(vehicle);
    }

    private void eventLog(String message, Exception e) {
        java.util.logging.Logger.getLogger(WaitlistReleaseListener.class.getName()).warning(message + " : " + e.getMessage());
    }

    @Override public void contextDestroyed(ServletContextEvent event) {
        if (scheduler != null) scheduler.shutdownNow();
    }
}
