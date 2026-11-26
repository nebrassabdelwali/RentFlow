
package ma.rentflow.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface Commande {

    String executer(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws Exception;
}
