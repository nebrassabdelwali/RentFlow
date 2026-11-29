
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Categorie;

public class CategorieAddCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            req.setAttribute("categorie", new Categorie());
            return "admin/categorie-form";
        }

        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        Categorie categorie = new Categorie();
        categorie.setNom(req.getParameter("nom"));
        categorie.setDescription(req.getParameter("description"));

        try {
            ApplicationContext.getCategorieService().creer(categorie);

            req.getSession().setAttribute(
                "succes",
                "La catégorie a été ajoutée avec succès."
            );

            return "redirect:/app/admin/categories";

        } catch (BusinessException e) {
            req.setAttribute("categorie", categorie);
            req.setAttribute("erreurs", e.getErreurs());

            return "admin/categorie-form";
        }
    }
}
