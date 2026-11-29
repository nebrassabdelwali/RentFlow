
package ma.rentflow.web.commande;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.Utilisateur;

/**
 * Signature électronique simple liée à la session authentifiée du client.
 */
public class ContractSignatureCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {

        Utilisateur u = CommandSupport.utilisateurCourant(req);

        if (u == null || !u.isClient()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        Integer clientId = CommandSupport.clientIdCourant(req);
        Integer id = CommandSupport.lireEntier(req, "id");

        if (clientId == null || id == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        Optional<Location> loc =
                ma.rentflow.configuration.ApplicationContext
                        .getLocationService()
                        .trouverPourClient(id, clientId);

        if (loc.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }

        // Enregistrement de la signature
        if ("POST".equalsIgnoreCase(req.getMethod())) {

            if (!CommandSupport.exigerPost(req, resp)) {
                return null;
            }

            String name = CommandSupport.lireTexte(req, "typedName");
            String consent = req.getParameter("consent");

            if (name == null || name.trim().length() < 3
                    || name.trim().length() > 160
                    || consent == null) {

                CommandSupport.ajouterFlashErreur(
                        req,
                        "Saisissez votre nom complet et confirmez votre consentement."
                );

                return "redirect:/app/client/signature?id=" + id;
            }

            name = name.trim();

            try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement check = c.prepareStatement(
                        "SELECT id FROM contract_signatures WHERE location_id = ?"
                )
            ) {

                check.setInt(1, id);

                try (java.sql.ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {
                        CommandSupport.ajouterFlashErreur(
                                req,
                                "Ce contrat a déjà été signé."
                        );

                        return "redirect:/app/client/contrat?id=" + id;
                    }
                }

                try (
                    PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO contract_signatures " +
                            "(location_id, signed_by_user_id, typed_name, consent) " +
                            "VALUES (?, ?, ?, 1)"
                    )
                ) {

                    ps.setInt(1, id);
                    ps.setInt(2, u.getId());
                    ps.setString(3, name);

                    ps.executeUpdate();
                }
            }

            ma.rentflow.util.NotificationUtil.notifyRole(
                    "ADMIN",
                    "Contrat signé",
                    "Le client a signé le contrat de la location #" + id + ".",
                    "CONTRAT",
                    "/app/locations"
            );

            CommandSupport.ajouterFlashSucces(
                    req,
                    "Votre signature électronique a été enregistrée."
            );

            return "redirect:/app/client/contrat?id=" + id;
        }

        // Affichage de la page de signature
        req.setAttribute("location", loc.get());

        try (
            Connection c = DatabaseConnection.getConnection();
            PreparedStatement ps = c.prepareStatement(
                    "SELECT typed_name, signed_at " +
                    "FROM contract_signatures WHERE location_id = ?"
            )
        ) {

            ps.setInt(1, id);

            try (java.sql.ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    req.setAttribute("alreadySigned", Boolean.TRUE);
                    req.setAttribute("signedName", rs.getString("typed_name"));
                    req.setAttribute("signedAt", rs.getTimestamp("signed_at"));
                }
            }
        }

        return "contract/signature";
    }
}
