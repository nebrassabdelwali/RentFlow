
package ma.rentflow.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.UtilisateurService;
import ma.rentflow.web.Commande;

public class ConnexionCommande implements Commande {

    private final UtilisateurService service =
            new UtilisateurService();

    @Override
    public String executer(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        String email = request.getParameter("email");
        String motDePasse = request.getParameter("motDePasse");

        Utilisateur utilisateur =
                service.authentifier(email, motDePasse);

        if (utilisateur == null) {
            request.setAttribute(
                    "erreur",
                    "Email ou mot de passe incorrect."
            );

            return "/WEB-INF/vues/login.jsp";
        }

        // إلغاء الجلسة القديمة
        HttpSession ancienneSession = request.getSession(false);

        if (ancienneSession != null) {
            ancienneSession.invalidate();
        }

        // إنشاء جلسة جديدة
        HttpSession session = request.getSession(true);

        // عدم تخزين كلمة المرور في الجلسة
        utilisateur.setMotDePasse(null);

        session.setAttribute("utilisateur", utilisateur);
        session.setAttribute("role", utilisateur.getRole());

        // توجيه المستخدم حسب الدور
        if (utilisateur.getRole() == Role.ADMIN) {
            return "REDIRECT:/app?action=admin";
        }

        return "REDIRECT:/app?action=client";
    }
}