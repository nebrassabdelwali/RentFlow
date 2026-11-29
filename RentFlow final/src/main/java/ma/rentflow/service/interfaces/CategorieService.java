package ma.rentflow.service.interfaces;

import java.util.List;
import java.util.Optional;

import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Categorie;

/** Gestion des catégories de véhicules. */
public interface CategorieService {

    /** Toutes les catégories (triées par nom, avec leur nombre de véhicules). */
    List<Categorie> lister();

    Optional<Categorie> trouverParId(int id);

    /**
     * Crée une catégorie.
     * Règles : nom obligatoire (2 à 80 caractères), unique (sans tenir compte de la casse
     * ni des accents) ; description facultative (255 caractères au plus).
     *
     * @return l'identifiant généré
     * @throws BusinessException règle non respectée
     */
    int creer(Categorie categorie) throws BusinessException;

    /**
     * Modifie une catégorie existante (mêmes règles que la création).
     *
     * @throws BusinessException catégorie introuvable ou règle non respectée
     */
    void modifier(Categorie categorie) throws BusinessException;

    /**
     * Supprime une catégorie.
     *
     * @throws BusinessException catégorie introuvable, ou encore associée à des véhicules
     */
    void supprimer(int id) throws BusinessException;
}