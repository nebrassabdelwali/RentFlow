package ma.rentflow.dao.interfaces;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutVehicule;

/** Accès aux données des véhicules (table vehicules). */
public interface VehiculeDAO {

    /**
     * Recherche administrateur. Chaque critère null est ignoré.
     * motCle filtre sur la marque ou le modèle.
     */
    List<Vehicule> rechercher(String motCle, Integer categorieId, StatutVehicule statut);

    /**
     * Catalogue client : véhicules au statut DISPONIBLE uniquement.
     * Si debut et fin sont tous deux renseignés, exclut aussi les véhicules
     * ayant une location non annulée qui chevauche [debut, fin[.
     * Les critères null sont ignorés.
     */
    List<Vehicule> rechercherDisponibles(String motCle, Integer categorieId, LocalDate debut, LocalDate fin);

    Optional<Vehicule> findById(int id);

    /**
     * Transactionnelle : lit le véhicule en posant un verrou de ligne
     * (SELECT ... FOR UPDATE). Sérialise les réservations concurrentes du même véhicule.
     */
    Optional<Vehicule> findByIdForUpdate(Connection connexion, int id);

    /** Vrai si un autre véhicule a déjà cette immatriculation (excludeId = 0 à la création). */
    boolean existsByImmatriculation(String immatriculation, int excludeId);

    /** Insère le véhicule et renvoie l'identifiant généré. */
    int insert(Vehicule vehicule);

    boolean update(Vehicule vehicule);

    boolean delete(int id);
}