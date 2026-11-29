package ma.rentflow.service.implementation;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.exception.DataAccessException;

/**
 * Centralise la mécanique d'une transaction : auto-commit, isolation READ_COMMITTED, commit,
 * rollback et restauration de l'état de la connexion (elle retourne au pool).
 */
final class TransactionHelper {

    private static final Logger LOG = Logger.getLogger(TransactionHelper.class.getName());

    static final String MSG_CONCURRENCE = "Opération simultanée détectée, réessayez.";

    @FunctionalInterface
    interface Travail<T> {
        T executer(Connection cx) throws BusinessException;
    }

    <T> T executer(Travail<T> travail) throws BusinessException {
        try (Connection cx = DatabaseConnection.getConnection()) {
            boolean ancienAutoCommit = cx.getAutoCommit();
            int ancienneIsolation = cx.getTransactionIsolation();
            try {
                // READ_COMMITTED : après le verrou FOR UPDATE, on voit les locations validées par les autres.
                cx.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                cx.setAutoCommit(false);
                T resultat = travail.executer(cx);
                cx.commit();
                return resultat;
            } catch (DataAccessException e) {
                annuler(cx);
                if (e.getCodeErreur() == 1213 || e.getCodeErreur() == 1205) {
                    throw new BusinessException(MSG_CONCURRENCE);
                }
                throw e;
            } catch (BusinessException | RuntimeException e) {
                annuler(cx);
                throw e;
            } catch (SQLException e) {
                annuler(cx);
                throw traduire(e);
            } finally {
                restaurer(cx, ancienAutoCommit, ancienneIsolation);
            }
        } catch (SQLException e) {
            throw traduire(e);
        }
    }

    /** Interblocage (1213) ou délai de verrou (1205) : message convivial ; sinon erreur technique. */
    private static BusinessException traduire(SQLException e) {
        if (e.getErrorCode() == 1213 || e.getErrorCode() == 1205) {
            return new BusinessException(MSG_CONCURRENCE);
        }
        throw new DataAccessException("Erreur SQL pendant la transaction.", e);
    }

    private static void annuler(Connection cx) {
        try {
            cx.rollback();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Échec du rollback", e);
        }
    }

    private static void restaurer(Connection cx, boolean autoCommit, int isolation) {
        try {
            cx.setAutoCommit(autoCommit);
            cx.setTransactionIsolation(isolation);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Échec de la restauration de la connexion", e);
        }
    }
}