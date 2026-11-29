package ma.rentflow.exception;

import java.sql.SQLException;

/**
 * Erreur d'accès aux données (enveloppe de SQLException).
 * Le message détaillé n'est jamais affiché à l'utilisateur : il sert aux journaux.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Code MySQL : doublon sur une contrainte UNIQUE. */
    private static final int MYSQL_DOUBLON = 1062;
    /** Code MySQL : suppression/modification d'une ligne référencée. */
    private static final int MYSQL_PARENT_REFERENCE = 1451;
    /** Code MySQL : insertion/modification vers une référence inexistante. */
    private static final int MYSQL_ENFANT_SANS_PARENT = 1452;

    private final String sqlState;
    private final int codeErreur;

    public DataAccessException(String message, SQLException cause) {
        super(message, cause);
        this.sqlState = cause != null ? cause.getSQLState() : null;
        this.codeErreur = cause != null ? cause.getErrorCode() : 0;
    }

    public DataAccessException(String message) {
        super(message);
        this.sqlState = null;
        this.codeErreur = 0;
    }

    public String getSqlState() {
        return sqlState;
    }

    public int getCodeErreur() {
        return codeErreur;
    }

    /** Vrai si l'erreur vient d'une contrainte UNIQUE (doublon). */
    public boolean isViolationUnicite() {
        return codeErreur == MYSQL_DOUBLON;
    }

    /** Vrai si l'erreur vient d'une clé étrangère. */
    public boolean isViolationCleEtrangere() {
        return codeErreur == MYSQL_PARENT_REFERENCE || codeErreur == MYSQL_ENFANT_SANS_PARENT;
    }

    /**
     * Vrai si le message MySQL d'origine cite la contrainte donnée
     * (ex. "uq_clients_email"), pour dire quel champ est en doublon.
     */
    public boolean violeContrainte(String nomContrainte) {
        Throwable cause = getCause();
        return cause != null && cause.getMessage() != null
                && nomContrainte != null && cause.getMessage().contains(nomContrainte);
    }
}