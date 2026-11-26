
package ma.rentflow.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.util.ControleAccesUtil;

import ma.rentflow.web.commande.ConnexionCommande;
import ma.rentflow.web.commande.DeconnexionCommande;
import ma.rentflow.web.commande.ListerClientsCommande;
import ma.rentflow.web.commande.AjouterClientCommande;
import ma.rentflow.web.commande.ModifierClientCommande;
import ma.rentflow.web.commande.SupprimerClientCommande;
import ma.rentflow.web.commande.VoirClientCommande;
import ma.rentflow.web.commande.DashboardCommande;

@WebServlet("/app")
public class FrontServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (action == null || action.isBlank()) {
            action = "connexion";
        }

        switch (action) {

            case "connexion":
                afficherConnexion(request, response);
                break;

            case "admin":
                executerCommande(
                        new DashboardCommande(),
                        request, response);
                break;

            case "client":
                if (ControleAccesUtil.exigerRole(
                        request, response, Role.CLIENT) != null) {

                    afficherVue(request, response,
                            "/WEB-INF/vues/client.jsp");
                }
                break;

            case "listerClients":
                executerCommande(
                        new ListerClientsCommande(),
                        request, response);
                break;

            case "voirClient":
                executerCommande(
                        new VoirClientCommande(),
                        request, response);
                break;

            case "ajouterClient":
                if (ControleAccesUtil.exigerRole(
                        request, response, Role.ADMIN) != null) {

                    afficherVue(request, response,
                            "/WEB-INF/vues/client-form.jsp");
                }
                break;

            case "modifierClient":
                executerCommande(
                        new ModifierClientCommande(),
                        request, response);
                break;

            default:
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Action inconnue.");
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (action == null || action.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Action manquante.");
            return;
        }

        switch (action) {

            case "connexion":
                executerCommande(
                        new ConnexionCommande(),
                        request, response);
                break;

            case "deconnexion":
                executerCommande(
                        new DeconnexionCommande(),
                        request, response);
                break;

            case "ajouterClient":
                executerCommande(
                        new AjouterClientCommande(),
                        request, response);
                break;

            case "modifierClient":
                executerCommande(
                        new ModifierClientCommande(),
                        request, response);
                break;

            case "supprimerClient":
                executerCommande(
                        new SupprimerClientCommande(),
                        request, response);
                break;

            default:
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Action inconnue.");
        }
    }

    // Afficher la page de connexion
    private void afficherConnexion(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        Utilisateur utilisateur =
                ControleAccesUtil.getUtilisateurConnecte(request);

        if (utilisateur != null) {

            if (utilisateur.getRole() == Role.ADMIN) {
                executerCommande(
                        new DashboardCommande(),
                        request, response);
                return;
            }

            if (utilisateur.getRole() == Role.CLIENT) {
                afficherVue(request, response,
                        "/WEB-INF/vues/client.jsp");
                return;
            }
        }

        afficherVue(request, response,
                "/WEB-INF/vues/login.jsp");
    }

    // Exécuter une commande
    private void executerCommande(
            Commande commande,
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {

            String resultat =
                    commande.executer(request, response);

            if (resultat == null || response.isCommitted()) {
                return;
            }

            if (resultat.startsWith("REDIRECT:")) {

                String destination =
                        resultat.substring("REDIRECT:".length());

                response.sendRedirect(
                        request.getContextPath() + destination);

                return;
            }

            afficherVue(request, response, resultat);

        } catch (Exception e) {

            throw new ServletException(
                    "Erreur pendant l'exécution de la commande.",
                    e);
        }
    }

    // Afficher une JSP
    private void afficherVue(
            HttpServletRequest request,
            HttpServletResponse response,
            String chemin)
            throws ServletException, IOException {

        request.getRequestDispatcher(chemin)
                .forward(request, response);
    }
}
