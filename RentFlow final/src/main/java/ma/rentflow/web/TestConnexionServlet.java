
package ma.rentflow.web;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.DatabaseConnection;

public class TestConnexionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection != null && connection.isValid(3)) {

                response.setStatus(HttpServletResponse.SC_OK);

                response.getWriter().println(
                        "<!DOCTYPE html>"
                        + "<html lang='fr'>"
                        + "<head><meta charset='UTF-8'>"
                        + "<title>Test RentFlow</title></head>"
                        + "<body>"
                        + "<h1>RentFlow : Connexion réussie !</h1>"
                        + "<p>Tomcat communique correctement avec MySQL.</p>"
                        + "<p>Connexion à la base de données : OK</p>"
                        + "</body></html>"
                );

            } else {

                response.setStatus(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                );

                response.getWriter().println(
                        "<h1>Connexion MySQL non valide.</h1>"
                );
            }

        } catch (SQLException | RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du test de connexion JDBC RentFlow.",
                    e
            );

            if (!response.isCommitted()) {
                response.setStatus(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                );

                response.getWriter().println(
                        "<h1>Erreur de connexion à la base de données.</h1>"
                        + "<p>Vérifie la configuration JDBC et MySQL.</p>"
                );
            }
        }
    }
}
