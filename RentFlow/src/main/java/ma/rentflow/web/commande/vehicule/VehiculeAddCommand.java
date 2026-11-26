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

public class VehiculeAddCommand implements Command {

    @Override
    public void execute(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        if ("GET".equalsIgnoreCase(request.getMethod())) {

            request.getRequestDispatcher(
                "/WEB-INF/vues/vehicules/ajouter.jsp"
            ).forward(request, response);

            return;
        }

        Vehicule vehicule = new Vehicule();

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

        // استقبال الصورة
        Part photoPart = request.getPart("photo");

        String photoPath = null;

        if (photoPart != null && photoPart.getSize() > 0) {

            String contentType = photoPart.getContentType();

            if (contentType == null || !contentType.startsWith("image/")) {
                request.setAttribute("erreur", "Veuillez choisir une image valide.");
                request.getRequestDispatcher(
                    "/WEB-INF/vues/vehicules/ajouter.jsp"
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
                request.getRequestDispatcher(
                    "/WEB-INF/vues/vehicules/ajouter.jsp"
                ).forward(request, response);
                return;
            }

            // إنشاء اسم فريد للصورة
            String fileName = UUID.randomUUID().toString() + extension;

            // مكان تخزين الصور
            String uploadDirectory = request.getServletContext()
                    .getRealPath("/uploads/vehicules");

            if (uploadDirectory == null) {
                throw new ServletException("Impossible de trouver le dossier uploads.");
            }

            Path directory = Paths.get(uploadDirectory);

            Files.createDirectories(directory);

            Path destination = directory.resolve(fileName);

            Files.copy(
                photoPart.getInputStream(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
            );

            // المسار الذي سيتخزن في قاعدة البيانات
            photoPath = "uploads/vehicules/" + fileName;
        }

        vehicule.setPhoto(photoPath);

        VehiculeService service = VehiculeModuleFactory.createService();

        boolean resultat = service.ajouterVehicule(vehicule);

        if (resultat) {

            response.sendRedirect(
                request.getContextPath() + "/app/vehicules"
            );

        } else {

            request.setAttribute(
                "erreur",
                "Erreur lors de l'ajout du véhicule."
            );

            request.getRequestDispatcher(
                "/WEB-INF/vues/vehicules/ajouter.jsp"
            ).forward(request, response);
        }
    }
}