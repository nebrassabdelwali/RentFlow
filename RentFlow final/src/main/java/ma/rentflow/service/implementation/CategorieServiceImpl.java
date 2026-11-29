
package ma.rentflow.service.implementation;

import java.text.Normalizer;
import java.util.List;
import java.util.Optional;

import ma.rentflow.dao.implementation.CategorieDAOImpl;
import ma.rentflow.dao.interfaces.CategorieDAO;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Categorie;
import ma.rentflow.service.interfaces.CategorieService;

/**
 * Implémentation des règles métier liées aux catégories.
 */
public class CategorieServiceImpl implements CategorieService {

    private final CategorieDAO categorieDAO;

    public CategorieServiceImpl() {
        this(new CategorieDAOImpl());
    }

    public CategorieServiceImpl(CategorieDAO categorieDAO) {
        if (categorieDAO == null) {
            throw new IllegalArgumentException("Le DAO ne peut pas être null.");
        }
        this.categorieDAO = categorieDAO;
    }

    @Override
    public List<Categorie> lister() {
        return categorieDAO.findAll();
    }

    @Override
    public Optional<Categorie> trouverParId(int id) {
        if (id <= 0) {
            return Optional.empty();
        }
        return categorieDAO.findById(id);
    }

    @Override
    public int creer(Categorie categorie) throws BusinessException {
        valider(categorie);

        String nom = categorie.getNom().trim();
        categorie.setNom(nom);

        if (nomExiste(nom, 0)) {
            throw new BusinessException(
                "Une catégorie portant ce nom existe déjà."
            );
        }

        return categorieDAO.insert(categorie);
    }

    @Override
    public void modifier(Categorie categorie) throws BusinessException {
        if (categorie == null || categorie.getId() <= 0) {
            throw new BusinessException("Catégorie invalide.");
        }

        if (categorieDAO.findById(categorie.getId()).isEmpty()) {
            throw new BusinessException("Catégorie introuvable.");
        }

        valider(categorie);

        String nom = categorie.getNom().trim();
        categorie.setNom(nom);

        if (nomExiste(nom, categorie.getId())) {
            throw new BusinessException(
                "Une autre catégorie porte déjà ce nom."
            );
        }

        if (!categorieDAO.update(categorie)) {
            throw new BusinessException(
                "La modification de la catégorie a échoué."
            );
        }
    }

    @Override
    public void supprimer(int id) throws BusinessException {
        if (id <= 0) {
            throw new BusinessException("Identifiant de catégorie invalide.");
        }

        if (categorieDAO.findById(id).isEmpty()) {
            throw new BusinessException("Catégorie introuvable.");
        }

        if (categorieDAO.countVehicules(id) > 0) {
            throw new BusinessException(
                "Impossible de supprimer cette catégorie : "
                + "elle est associée à un ou plusieurs véhicules."
            );
        }

        if (!categorieDAO.delete(id)) {
            throw new BusinessException(
                "La suppression de la catégorie a échoué."
            );
        }
    }

    /**
     * Vérifie les données saisies.
     */
    private void valider(Categorie categorie) throws BusinessException {
        if (categorie == null) {
            throw new BusinessException("Les données de la catégorie sont absentes.");
        }

        String nom = categorie.getNom();

        if (nom == null || nom.trim().length() < 2) {
            throw new BusinessException(
                "Le nom doit contenir au moins 2 caractères."
            );
        }

        if (nom.trim().length() > 80) {
            throw new BusinessException(
                "Le nom ne doit pas dépasser 80 caractères."
            );
        }

        String description = categorie.getDescription();

        if (description != null && description.length() > 255) {
            throw new BusinessException(
                "La description ne doit pas dépasser 255 caractères."
            );
        }
    }

    /**
     * Recherche un doublon sans tenir compte de la casse ni des accents.
     */
    private boolean nomExiste(String nom, int excludeId) {
        String nomNormalise = normaliser(nom);

        return categorieDAO.findAll().stream()
            .filter(c -> c.getId() != excludeId)
            .anyMatch(c -> normaliser(c.getNom()).equals(nomNormalise));
    }

    /**
     * Supprime les accents et uniformise la casse.
     */
    private String normaliser(String texte) {
        if (texte == null) {
            return "";
        }

        String sansAccents = Normalizer.normalize(
            texte.trim(),
            Normalizer.Form.NFD
        ).replaceAll("\\p{M}+", "");

        return sansAccents.toLowerCase(java.util.Locale.ROOT);
    }
}
