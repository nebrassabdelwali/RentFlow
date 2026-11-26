package ma.rentflow.web.commande.vehicule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import ma.rentflow.model.Vehicule;
import ma.rentflow.service.VehiculeService;
import ma.rentflow.util.VehiculeModuleFactory;
import ma.rentflow.web.commande.Command;

public class VehiculeEditCommand implements Command {

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        VehiculeService service = VehiculeModuleFactory.createService();

        // Récupérer l'identifiant
        int id = Integer.parseInt(request.getParameter("id"));

        // Récupérer le véhicule existant
        Vehicule vehicule = service.chercherParId(id);

        if (vehicule == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Afficher le formulaire
        if ("GET".equalsIgnoreCase(request.getMethod())) {

            request.setAttribute("vehicule", vehicule);

            request.getRequestDispatcher(
                "/WEB-INF/vues/vehicules/modifier.jsp"
            ).forward(request, response);

            return;
        }

        // Modifier les informations
        vehicule.setMarque(request.getParameter("marque"));
        vehicule.setModele(request.getParameter("modele"));
        vehicule.setImmatriculation(request.getParameter("immatriculation"));

        vehicule.setCategorieId(
            Integer.parseInt(request.getParameter("categorieId"))
        );

        vehicule.setPrixJournalier(
            Double.parseDouble(request.getParameter("prixJournalier"))
        );

        vehicule.setStatut(request.getParameter("statut"));
        vehicule.setDescription(request.getParameter("description"));

        // Conserver l'ancienne photo par défaut
        Part photoPart = request.getPart("photo");

        if (photoPart != null && photoPart.getSize() > 0) {

            String contentType = photoPart.getContentType();

            if (contentType == null || !contentType.startsWith("image/")) {
                request.setAttribute("erreur", "Veuillez choisir une image valide.");
                request.setAttribute("vehicule", vehicule);

                request.getRequestDispatcher(
                    "/WEB-INF/vues/vehicules/modifier.jsp"
                ).forward(request, response);

                return;
            }

            String originalName = photoPart.getSubmittedFileName();
            String extension = "";

            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(
                    originalName.lastIndexOf(".")
                ).toLowerCase();
            }

            if (!extension.matches("\\.(jpg|jpeg|png|gif|webp)")) {
                request.setAttribute("erreur", "Format image non autorisé.");
                request.setAttribute("vehicule", vehicule);

                request.getRequestDispatcher(
                    "/WEB-INF/vues/vehicules/modifier.jsp"
                ).forward(request, response);

                return;
            }

            // Créer un nom unique
            String fileName = UUID.randomUUID().toString() + extension;

            // Dossier de stockage
            String uploadDirectory = request.getServletContext()
                    .getRealPath("/uploads/vehicules");

            if (uploadDirectory == null) {
                throw new ServletException(
                    "Impossible de trouver le dossier uploads."
                );
            }

            Path directory = Paths.get(uploadDirectory);

            Files.createDirectories(directory);

            Path destination = directory.resolve(fileName);

            Files.copy(
                photoPart.getInputStream(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
            );

            // Enregistrer le nouveau chemin
            vehicule.setPhoto("uploads/vehicules/" + fileName);
        }

        // Mettre à jour dans la base de données
        boolean resultat = service.modifierVehicule(vehicule);

        if (resultat) {

            response.sendRedirect(
                request.getContextPath() + "/app/vehicules"
            );

        } else {

            request.setAttribute("erreur", "Erreur lors de la modification.");
            request.setAttribute("vehicule", vehicule);

            request.getRequestDispatcher(
                "/WEB-INF/vues/vehicules/modifier.jsp"
            ).forward(request, response);
        }
    }
}