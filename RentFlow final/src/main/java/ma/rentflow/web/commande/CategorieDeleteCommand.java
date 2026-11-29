
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.exception.BusinessException;

public class CategorieDeleteCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        int id;

        try {
            id = Integer.parseInt(req.getParameter("id"));
        } catch (NumberFormatException e) {
            req.getSession().setAttribute(
                "erreur",
                "Identifiant de catégorie invalide."
            );
            return "redirect:/app/admin/categories";
        }

        try {
            ApplicationContext.getCategorieService().supprimer(id);

            req.getSession().setAttribute(
                "succes",
                "La catégorie a été supprimée avec succès."
            );

        } catch (BusinessException e) {
            req.getSession().setAttribute(
                "erreur",
                e.getMessage()
            );
        }

        return "redirect:/app/admin/categories";
    }
}
