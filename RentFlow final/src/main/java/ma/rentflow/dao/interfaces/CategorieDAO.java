package ma.rentflow.dao.interfaces;

import java.util.List;
import java.util.Optional;

import ma.rentflow.modele.Categorie;

/** Accès aux données des catégories (table categories). */
public interface CategorieDAO {

    /** Toutes les catégories, triées par nom, avec le nombre de véhicules de chacune. */
    List<Categorie> findAll();

    /** Une catégorie par identifiant (avec son nombre de véhicules). */
    Optional<Categorie> findById(int id);

    /** Vrai si une autre catégorie porte déjà ce nom (excludeId = 0 à la création). */
    boolean existsByNom(String nom, int excludeId);

    /** Insère la catégorie et renvoie l'identifiant généré. */
    int insert(Categorie categorie);

    /** Met à jour nom et description. Renvoie false si l'identifiant n'existe pas. */
    boolean update(Categorie categorie);

    /** Supprime la catégorie. Renvoie false si l'identifiant n'existe pas. */
    boolean delete(int id);

    /** Nombre de véhicules rattachés à la catégorie. */
    int countVehicules(int categorieId);
}