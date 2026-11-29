package ma.rentflow.configuration;

import java.sql.Connection;
import java.sql.SQLException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import ma.rentflow.exception.DataAccessException;

/**
 * Point d'accès unique à la base de données.
 * La DataSource (Tomcat JDBC Pool) est déclarée dans META-INF/context.xml
 * et récupérée par JNDI. Les connexions sont à fermer par l'appelant
 * (try-with-resources) : la fermeture les rend au pool.
 *
 * Note : "javax.naming" et "javax.sql" font partie du JDK (Java SE) et restent
 * en javax même avec Jakarta EE 10 : seuls les paquets javax.servlet etc. ont migré.
 */
public final class DatabaseConnection {

    /** Nom JNDI de la DataSource. */
    public static final String JNDI_NAME = "java:comp/env/jdbc/RentFlowDB";

    private static volatile DataSource dataSource;

    private DatabaseConnection() {
    }

    /** Renvoie la DataSource (recherche JNDI à la première utilisation). */
    public static DataSource getDataSource() {
        DataSource ds = dataSource;
        if (ds == null) {
            synchronized (DatabaseConnection.class) {
                ds = dataSource;
                if (ds == null) {
                    try {
                        Context contexte = new InitialContext();
                        ds = (DataSource) contexte.lookup(JNDI_NAME);
                        dataSource = ds;
                    } catch (NamingException e) {
                        DataAccessException erreur = new DataAccessException(
                                "DataSource JNDI introuvable : " + JNDI_NAME + " (" + e.getMessage() + ")");
                        erreur.initCause(e);
                        throw erreur;
                    }
                }
            }
        }
        return ds;
    }

    /** Ouvre une connexion du pool. A fermer par l'appelant. */
    public static Connection getConnection() {
        try {
            return getDataSource().getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("Impossible d'obtenir une connexion à la base de données.", e);
        }
    }

    /** Oublie la DataSource en cache (arrêt de l'application). */
    public static void reinitialiser() {
        synchronized (DatabaseConnection.class) {
            dataSource = null;
        }
    }
}