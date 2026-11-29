
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Categorie;

public class CategorieEditCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            int id = lireId(req);

            Optional<Categorie> resultat =
                    ApplicationContext.getCategorieService().trouverParId(id);

            if (resultat.isEmpty()) {
                req.setAttribute("erreur", "Catégorie introuvable.");
                return "admin/categories";
            }

            req.setAttribute("categorie", resultat.get());
            return "admin/categorie-form";
        }

        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        int id = lireId(req);

        Categorie categorie = new Categorie();
        categorie.setId(id);
        categorie.setNom(req.getParameter("nom"));
        categorie.setDescription(req.getParameter("description"));

        try {
            ApplicationContext.getCategorieService().modifier(categorie);

            req.getSession().setAttribute(
                "succes",
                "La catégorie a été modifiée avec succès."
            );

            return "redirect:/app/admin/categories";

        } catch (BusinessException e) {
            req.setAttribute("categorie", categorie);
            req.setAttribute("erreurs", e.getErreurs());

            return "admin/categorie-form";
        }
    }

    private int lireId(HttpServletRequest req) {
        try {
            return Integer.parseInt(req.getParameter("id"));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
