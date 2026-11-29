
package ma.rentflow.configuration;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class DatabaseContextListener implements ServletContextListener {

    private static final Logger LOG =
            Logger.getLogger(DatabaseContextListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent evenement) {

        LOG.info("Démarrage de l'application RentFlow.");

        try {
            // Initialiser les services de l'application.
            ApplicationContext.initialiser();

            // Vérifier la connexion à MySQL.
            testerConnexion(evenement);
            // Résumé quotidien dans l'espace notifications (08:00 Africa/Casablanca).
            DailyRecapScheduler.start();

        } catch (RuntimeException e) {

            LOG.log(
                    Level.SEVERE,
                    "Initialisation de RentFlow impossible.",
                    e
            );

            throw e;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evenement) {

        LOG.info("Arrêt de l'application RentFlow.");

        try {
            DailyRecapScheduler.stop();
            DatabaseConnection.reinitialiser();

        } catch (RuntimeException e) {

            LOG.log(
                    Level.WARNING,
                    "Erreur lors de la fermeture des connexions.",
                    e
            );

        } finally {
            desenregistrerDrivers();
        }
    }

    private void testerConnexion(ServletContextEvent evenement) {

        try (Connection connexion = DatabaseConnection.getConnection()) {

            if (connexion != null && connexion.isValid(3)) {

                LOG.info("Connexion à la base RentFlow : OK.");

            } else {

                LOG.severe(
                        "Connexion à la base RentFlow : connexion non valide."
                );
            }

        } catch (SQLException | RuntimeException e) {

            LOG.log(
                    Level.SEVERE,
                    "Connexion à la base RentFlow : ÉCHEC.",
                    e
            );

            evenement.getServletContext().log(
                    "Impossible de vérifier la connexion MySQL.",
                    e
            );
        }
    }

    private void desenregistrerDrivers() {

        ClassLoader chargeurApplication =
                DatabaseContextListener.class.getClassLoader();

        for (Driver driver :
                Collections.list(DriverManager.getDrivers())) {

            if (driver.getClass().getClassLoader()
                    == chargeurApplication) {

                try {

                    DriverManager.deregisterDriver(driver);

                    LOG.info(
                            "Driver JDBC désenregistré : "
                                    + driver.getClass().getName()
                    );

                } catch (SQLException e) {

                    LOG.log(
                            Level.WARNING,
                            "Impossible de désenregistrer le driver JDBC.",
                            e
                    );
                }
            }
        }
    }
}
