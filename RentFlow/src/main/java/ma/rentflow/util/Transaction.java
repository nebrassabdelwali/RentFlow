package ma.rentflow.util;

import java.sql.Connection;
import java.sql.SQLException;

import ma.rentflow.configuration.ConnexionBD;

// Exécute un travail JDBC dans une transaction :
// commit si tout réussit, rollback au premier échec.
public final class Transaction {

    @FunctionalInterface
    public interface Travail<T> {
        T executer(Connection cn) throws SQLException, MetierException;
    }

    private Transaction() {
        // Classe utilitaire
    }

    public static <T> T executer(Travail<T> travail)
            throws SQLException, MetierException {

        try (Connection cn = ConnexionBD.getConnection()) {

            cn.setAutoCommit(false);

            try {
                T resultat = travail.executer(cn);
                cn.commit();
                return resultat;

            } catch (Exception e) {
                cn.rollback();
                throw e;
            }
        }
    }
}
