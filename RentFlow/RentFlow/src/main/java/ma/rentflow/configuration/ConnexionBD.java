
package ma.rentflow.configuration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionBD {


private static final String URL =
    "jdbc:mysql://localhost:3306/rentflow"
    + "?useSSL=false"
    + "&allowPublicKeyRetrieval=true"
    + "&serverTimezone=Africa/Casablanca"
    + "&characterEncoding=UTF-8";


    private static final String USER = "rentflow_user";
    private static final String PASSWORD = "0000";

    private ConnexionBD() {
    }

    public static Connection getConnection() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "MySQL JDBC Driver introuvable.", e
            );
        }

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }
}
