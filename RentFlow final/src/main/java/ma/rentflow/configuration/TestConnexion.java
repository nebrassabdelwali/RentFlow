package ma.rentflow.configuration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Test autonome de la connexion MySQL (hors Tomcat).
 * Variables d'environnement : RENTFLOW_DB_URL, RENTFLOW_DB_USER, RENTFLOW_DB_PASSWORD.
 * Aucun identifiant dans le code.
 */
public final class TestConnexion {

    private TestConnexion() {
    }

    public static void main(String[] args) {
        String url = System.getenv("RENTFLOW_DB_URL");
        String utilisateur = System.getenv("RENTFLOW_DB_USER");
        String motDePasse = System.getenv("RENTFLOW_DB_PASSWORD");

        if (url == null || utilisateur == null || motDePasse == null) {
            System.err.println("Variables manquantes : RENTFLOW_DB_URL, RENTFLOW_DB_USER, RENTFLOW_DB_PASSWORD.");
            System.err.println("Exemple d'URL : jdbc:mysql://localhost:3306/rentflow?useUnicode=true"
                    + "&characterEncoding=UTF-8&serverTimezone=Africa/Casablanca");
            System.exit(1);
            return;
        }

        try (Connection cx = DriverManager.getConnection(url, utilisateur, motDePasse);
                Statement st = cx.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM utilisateurs")) {
            rs.next();
            System.out.println("Connexion réussie. Comptes utilisateurs en base : " + rs.getInt(1));
        } catch (SQLException e) {
            System.err.println("Échec de la connexion : " + e.getMessage() + " (SQLState " + e.getSQLState() + ")");
            System.exit(1);
        }
    }
}