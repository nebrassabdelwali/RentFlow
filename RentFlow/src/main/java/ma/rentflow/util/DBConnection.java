package ma.rentflow.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

	private static final String URL =
		    "jdbc:mysql://localhost:3306/rentflow_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";

    private static final String PASSWORD = "0000";

    private DBConnection() {
    }

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(URL, USER, PASSWORD);

        } catch (ClassNotFoundException e) {

            throw new IllegalStateException(
                    "MySQL Connector/J absent du Build Path.", e);

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Connexion MySQL impossible. Verifiez DBConnection et MySQL.",
                    e);
        }
    }
}