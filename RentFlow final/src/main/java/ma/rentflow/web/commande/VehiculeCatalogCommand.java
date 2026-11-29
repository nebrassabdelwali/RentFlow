
package ma.rentflow.web.commande;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.Categorie;
import ma.rentflow.modele.Vehicule;

public class VehiculeCatalogCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        String motCle = CommandSupport.lireTexte(req, "motCle");
        Integer categorieId = CommandSupport.lireEntier(req, "categorieId");

        String debutParam = CommandSupport.lireTexte(req, "debut");
        String finParam = CommandSupport.lireTexte(req, "fin");

        LocalDate debut = null;
        LocalDate fin = null;

        try {
            if (debutParam != null && !debutParam.isBlank()) {
                debut = LocalDate.parse(debutParam);
            }

            if (finParam != null && !finParam.isBlank()) {
                fin = LocalDate.parse(finParam);
            }

            if (debut != null && fin != null && fin.isBefore(debut)) {
                req.setAttribute("erreur",
                        "La date de retour doit être après la date de départ.");
            } else if ((debut == null) != (fin == null)) {
                req.setAttribute("erreur",
                        "Veuillez renseigner les deux dates de réservation.");
            }

        } catch (DateTimeParseException e) {
            req.setAttribute("erreur", "Format de date invalide.");
            debut = null;
            fin = null;
        }

        List<Vehicule> vehicules =
                ApplicationContext.getVehiculeService()
                        .listerCatalogue(motCle, categorieId, debut, fin);

        List<Categorie> categories =
                ApplicationContext.getCategorieService().lister();

        req.setAttribute("vehicules", vehicules);
        req.setAttribute("categories", categories);
        req.setAttribute("motCle", motCle);
        req.setAttribute("categorieId", categorieId);
        req.setAttribute("debut", debutParam);
        req.setAttribute("fin", finParam);

        String devise = (String) req.getSession().getAttribute("deviseAffichage");
        if (devise == null || !("MAD".equals(devise) || "EUR".equals(devise) || "USD".equals(devise))) devise = "MAD";
        java.math.BigDecimal taux = java.math.BigDecimal.ONE;
        try (java.sql.Connection c = ma.rentflow.configuration.DatabaseConnection.getConnection();
             java.sql.PreparedStatement p = c.prepareStatement("SELECT mad_pour_une_unite FROM taux_change WHERE devise=? AND actif=1")) {
            p.setString(1, devise);
            try (java.sql.ResultSet rs = p.executeQuery()) { if (rs.next()) taux = rs.getBigDecimal(1); }
        } catch (Exception ex) { devise = "MAD"; taux = java.math.BigDecimal.ONE; }
        req.setAttribute("deviseAffichage", devise);
        req.setAttribute("tauxAffichage", taux);

        return "client/catalogue";
    }
}
