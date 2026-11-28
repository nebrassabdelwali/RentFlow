package ma.rentflow.configuration;

import java.sql.Connection;
import java.sql.SQLException;

import ma.rentflow.util.DBConnection;

// Accès à la base pour le module Clients et authentification.
// Il réutilise DBConnection de l'équipe : la configuration MySQL
// (URL, utilisateur, mot de passe) n'est écrite qu'à un seul endroit.
public final class ConnexionBD {

    private ConnexionBD() {
        // Classe utilitaire
    }

    public static Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }
}
