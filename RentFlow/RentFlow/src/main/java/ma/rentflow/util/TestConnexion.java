
package ma.rentflow.util;

import java.sql.Connection;
import ma.rentflow.configuration.ConnexionBD;

public class TestConnexion {

    public static void main(String[] args) {

        try (Connection cn = ConnexionBD.getConnection()) {

            if (cn != null && !cn.isClosed()) {
                System.out.println(
                    "Connexion MySQL reussie !"
                );
            }

        } catch (Exception e) {
            System.out.println(
                "Erreur de connexion : " + e.getMessage()
            );
            e.printStackTrace();
        }
    }
}
