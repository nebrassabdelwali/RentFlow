package ma.rentflow.service.interfaces;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutVehicule;

/** Gestion du parc de véhicules et du catalogue client. */
public interface VehiculeService {

    /**
     * Recherche administrateur (tous statuts). Chaque critère null ou vide est ignoré :
     * motCle (marque ou modèle), catégorie, statut.
     */
    List<Vehicule> rechercher(String motCle, Integer categorieId, StatutVehicule statut);

    /**
     * Catalogue client : uniquement les véhicules DISPONIBLES. Si debut et fin sont
     * fournis, exclut ceux déjà loués (location non annulée) sur cette période.
     * Si une seule des deux dates est fournie, ou si fin n'est pas après debut,
     * les dates sont ignorées.
     */
    List<Vehicule> listerCatalogue(String motCle, Integer categorieId, LocalDate debut, LocalDate fin);

    Optional<Vehicule> trouverParId(int id);

    /**
     * Crée un véhicule.
     * Règles : catégorie existante ; marque et modèle obligatoires (60 caractères au plus) ;
     * immatriculation obligatoire (20 caractères au plus) et unique ; prix journalier
     * strictement positif (au plus 99 999,99) ; description facultative (500 caractères
     * au plus) ; photo facultative : chemin relatif sans ".." se terminant par
     * .jpg, .jpeg, .png, .webp ou .svg (image par défaut sinon) ; statut obligatoire.
     *
     * @return l'identifiant généré
     * @throws BusinessException règle non respectée
     */
    int creer(Vehicule vehicule) throws BusinessException;

    /**
     * Modifie un véhicule existant (mêmes règles que la création).
     *
     * @throws BusinessException véhicule introuvable ou règle non respectée
     */
    void modifier(Vehicule vehicule) throws BusinessException;

    /**
     * Supprime un véhicule.
     *
     * @throws BusinessException véhicule introuvable ou déjà utilisé dans des locations
     *                           (on le met alors HORS_SERVICE plutôt que de le supprimer)
     */
    void supprimer(int id) throws BusinessException;
}