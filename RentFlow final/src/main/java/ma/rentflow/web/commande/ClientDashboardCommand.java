
package ma.rentflow.web.commande;

import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.modele.enumeration.StatutLocation;

public class ClientDashboardCommand implements Command {

    @Override
    public String execute(
            HttpServletRequest req,
            HttpServletResponse resp) throws Exception {

        Utilisateur utilisateur = CommandSupport.utilisateurCourant(req);

        if (utilisateur == null || utilisateur.getId() <= 0) {
            return "redirect:/app/login";
        }

        if (!utilisateur.isClient()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        Optional<Client> resultat =
                ApplicationContext.getClientService()
                        .trouverParUtilisateurId(utilisateur.getId());

        if (resultat.isEmpty()) {
            req.setAttribute(
                    "erreur",
                    "Profil client introuvable.");

            return "client/dashboard";
        }

        Client client = resultat.get();

        List<Location> locations =
                ApplicationContext.getLocationService()
                        .listerParClient(client.getId());

        long totalLocations = locations.size();

        long locationsEnAttente = locations.stream()
                .filter(l -> l.getStatut() == StatutLocation.EN_ATTENTE)
                .count();

        long locationsConfirmees = locations.stream()
                .filter(l -> l.getStatut() == StatutLocation.CONFIRMEE)
                .count();

        long locationsTerminees = locations.stream()
                .filter(l -> l.getStatut() == StatutLocation.TERMINEE)
                .count();

        List<Location> locationsRecentes = locations.stream()
                .limit(5)
                .toList();

        req.setAttribute("client", client);
        req.setAttribute("locations", locations);
        req.setAttribute("totalLocations", totalLocations);
        req.setAttribute("locationsEnAttente", locationsEnAttente);
        req.setAttribute("locationsConfirmees", locationsConfirmees);
        req.setAttribute("locationsTerminees", locationsTerminees);
        req.setAttribute("locationsRecentes", locationsRecentes);

        return "client/dashboard";
    }
}
