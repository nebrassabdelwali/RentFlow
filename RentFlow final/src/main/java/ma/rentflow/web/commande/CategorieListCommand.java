
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;

public class CategorieListCommand implements Command {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        req.setAttribute(
            "categories",
            ApplicationContext.getCategorieService().lister()
        );

        return "admin/categories";
    }
}
