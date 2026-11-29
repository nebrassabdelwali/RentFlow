package ma.rentflow.service.implementation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import ma.rentflow.dao.implementation.CategorieDAOImpl;
import ma.rentflow.dao.implementation.LocationDAOImpl;
import ma.rentflow.dao.implementation.VehiculeDAOImpl;
import ma.rentflow.dao.interfaces.CategorieDAO;
import ma.rentflow.dao.interfaces.LocationDAO;
import ma.rentflow.dao.interfaces.VehiculeDAO;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutVehicule;
import ma.rentflow.service.interfaces.VehiculeService;
import ma.rentflow.util.ValidationUtil;

/**
 * Implémentation des règles métier du parc automobile.
 */
public class VehiculeServiceImpl implements VehiculeService {

    private static final BigDecimal PRIX_MAXIMUM =
            new BigDecimal("99999.99");

    private final VehiculeDAO vehiculeDAO;
    private final CategorieDAO categorieDAO;
    private final LocationDAO locationDAO;

    public VehiculeServiceImpl() {
        this(new VehiculeDAOImpl(), new CategorieDAOImpl(), new LocationDAOImpl());
    }

    public VehiculeServiceImpl(VehiculeDAO vehiculeDAO) {
        this(vehiculeDAO, new CategorieDAOImpl(), new LocationDAOImpl());
    }

    public VehiculeServiceImpl(
            VehiculeDAO vehiculeDAO,
            CategorieDAO categorieDAO,
            LocationDAO locationDAO) {

        this.vehiculeDAO = Objects.requireNonNull(
                vehiculeDAO, "VehiculeDAO ne peut pas être null.");
        this.categorieDAO = Objects.requireNonNull(
                categorieDAO, "CategorieDAO ne peut pas être null.");
        this.locationDAO = Objects.requireNonNull(
                locationDAO, "LocationDAO ne peut pas être null.");
    }

    @Override
    public List<Vehicule> rechercher(
            String motCle,
            Integer categorieId,
            StatutVehicule statut) {

        verifierCategorieId(categorieId);
        return vehiculeDAO.rechercher(
                ValidationUtil.nettoyer(motCle), categorieId, statut);
    }

    @Override
    public List<Vehicule> listerCatalogue(
            String motCle,
            Integer categorieId,
            java.time.LocalDate debut,
            java.time.LocalDate fin) {

        verifierCategorieId(categorieId);

        // Le contrat prévoit d'ignorer les dates si elles sont incomplètes ou incohérentes.
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            debut = null;
            fin = null;
        }

        return vehiculeDAO.rechercherDisponibles(
                ValidationUtil.nettoyer(motCle), categorieId, debut, fin);
    }

    @Override
    public Optional<Vehicule> trouverParId(int id) {
        if (id <= 0) {
            return Optional.empty();
        }
        return vehiculeDAO.findById(id);
    }

    @Override
    public int creer(Vehicule vehicule) throws BusinessException {
        valider(vehicule);

        String immatriculation = normaliserImmatriculation(
                vehicule.getImmatriculation());

        if (vehiculeDAO.existsByImmatriculation(immatriculation, 0)) {
            throw new BusinessException(
                    "Cette immatriculation est déjà utilisée.");
        }

        vehicule.setImmatriculation(immatriculation);
        return vehiculeDAO.insert(vehicule);
    }

    @Override
    public void modifier(Vehicule vehicule) throws BusinessException {
        if (vehicule == null || vehicule.getId() <= 0) {
            throw new BusinessException("Identifiant du véhicule invalide.");
        }

        if (vehiculeDAO.findById(vehicule.getId()).isEmpty()) {
            throw new BusinessException("Véhicule introuvable.");
        }

        valider(vehicule);

        String immatriculation = normaliserImmatriculation(
                vehicule.getImmatriculation());

        if (vehiculeDAO.existsByImmatriculation(
                immatriculation, vehicule.getId())) {
            throw new BusinessException(
                    "Cette immatriculation est déjà utilisée par un autre véhicule.");
        }

        vehicule.setImmatriculation(immatriculation);

        if (!vehiculeDAO.update(vehicule)) {
            throw new BusinessException(
                    "La modification du véhicule a échoué.");
        }
    }

    @Override
    public void supprimer(int id) throws BusinessException {
        if (id <= 0) {
            throw new BusinessException("Identifiant du véhicule invalide.");
        }

        Vehicule vehicule = vehiculeDAO.findById(id)
                .orElseThrow(() ->
                        new BusinessException("Véhicule introuvable."));

        if (locationDAO.countByVehicule(id) > 0) {
            // Un véhicule ayant un historique de location est conservé,
            // mais rendu indisponible à toute nouvelle réservation.
            vehicule.setStatut(StatutVehicule.HORS_SERVICE);

            if (!vehiculeDAO.update(vehicule)) {
                throw new BusinessException(
                        "Impossible de mettre le véhicule hors service.");
            }
            return;
        }

        if (!vehiculeDAO.delete(id)) {
            throw new BusinessException(
                    "La suppression du véhicule a échoué.");
        }
    }

    private void valider(Vehicule vehicule) throws BusinessException {
        if (vehicule == null) {
            throw new BusinessException("Les données du véhicule sont obligatoires.");
        }

        String marque = ValidationUtil.nettoyer(vehicule.getMarque());
        String modele = ValidationUtil.nettoyer(vehicule.getModele());
        String immatriculation = ValidationUtil.nettoyer(
                vehicule.getImmatriculation());

        if (marque.isEmpty() || modele.isEmpty()) {
            throw new BusinessException("La marque et le modèle sont obligatoires.");
        }
        if (marque.length() > 60 || modele.length() > 60) {
            throw new BusinessException(
                    "La marque et le modèle ne doivent pas dépasser 60 caractères.");
        }
        if (immatriculation.isEmpty() || immatriculation.length() > 20) {
            throw new BusinessException(
                    "L'immatriculation est obligatoire et ne doit pas dépasser 20 caractères.");
        }
        if (vehicule.getCategorieId() <= 0
                || categorieDAO.findById(vehicule.getCategorieId()).isEmpty()) {
            throw new BusinessException("Veuillez sélectionner une catégorie existante.");
        }

        BigDecimal prix = vehicule.getPrixJournalier();
        if (prix == null || prix.compareTo(BigDecimal.ZERO) <= 0
                || prix.compareTo(PRIX_MAXIMUM) > 0) {
            throw new BusinessException(
                    "Le prix journalier doit être positif et ne pas dépasser 99 999,99.");
        }

        if (vehicule.getDescription() != null
                && vehicule.getDescription().length() > 500) {
            throw new BusinessException(
                    "La description ne doit pas dépasser 500 caractères.");
        }

        if (!ValidationUtil.photoValide(vehicule.getPhoto())) {
            throw new BusinessException("Le chemin ou le format de la photo est invalide.");
        }

        if (vehicule.getStatut() == null) {
            throw new BusinessException("Le statut du véhicule est obligatoire.");
        }

        vehicule.setMarque(marque);
        vehicule.setModele(modele);
        vehicule.setImmatriculation(immatriculation);
        vehicule.setPrixJournalier(prix.setScale(2, RoundingMode.HALF_UP));

        if (ValidationUtil.estVide(vehicule.getPhoto())) {
            vehicule.setPhoto(Vehicule.PHOTO_PAR_DEFAUT);
        } else {
            vehicule.setPhoto(vehicule.getPhoto().trim());
        }

        if (vehicule.getDescription() != null) {
            vehicule.setDescription(vehicule.getDescription().trim());
        }
    }

    private void verifierCategorieId(Integer categorieId) {
        if (categorieId != null && categorieId <= 0) {
            throw new IllegalArgumentException("Identifiant de catégorie invalide.");
        }
    }

    private String normaliserImmatriculation(String valeur) {
        return ValidationUtil.nettoyer(valeur).toUpperCase(java.util.Locale.ROOT);
    }
}
