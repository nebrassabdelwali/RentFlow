package ma.rentflow.web.commande.client;

import java.io.IOException;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.modele.Client;
import ma.rentflow.web.commande.Vue;

// Code commun aux commandes ClientAddCommand et ClientEditCommand
final class ClientFormulaire {

    static final String VUE = "/WEB-INF/vues/clients/client-form.jsp";

    private ClientFormulaire() {
        // Classe utilitaire
    }

    // Construire un client à partir des champs du formulaire
    static Client lire(HttpServletRequest request) {

        Client client = new Client();

        client.setNom(texte(request, "nom"));
        client.setPrenom(texte(request, "prenom"));
        client.setEmail(texte(request, "email"));
        client.setTelephone(texte(request, "telephone"));
        client.setAdresse(texte(request, "adresse"));

        return client;
    }

    // Afficher le formulaire avec les valeurs saisies et les messages d'erreur
    static void afficher(HttpServletRequest request,
                         HttpServletResponse response,
                         Client client,
                         Map<String, String> erreurs,
                         String erreurGenerale)
            throws ServletException, IOException {

        request.setAttribute("client", client);
        request.setAttribute("erreurs", erreurs);
        request.setAttribute("erreur", erreurGenerale);

        Vue.afficher(request, response, VUE);
    }

    private static String texte(HttpServletRequest request, String nom) {

        String valeur = request.getParameter(nom);

        return valeur == null ? "" : valeur.trim();
    }
}
