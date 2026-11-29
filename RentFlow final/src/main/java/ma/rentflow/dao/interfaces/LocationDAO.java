package ma.rentflow.dao.interfaces;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import ma.rentflow.modele.Location;
import ma.rentflow.modele.enumeration.StatutLocation;

/** Accès aux données des locations (table locations). */
public interface LocationDAO {

    /**
     * Locations (les plus récentes d'abord), avec nom du client, véhicule et montant payé.
     * Chaque critère null ou vide est ignoré ; motCle filtre sur le client, la marque,
     * le modèle ou l'immatriculation.
     */
    List<Location> rechercher(StatutLocation statut, String motCle);

    /** Historique complet d'un client (les plus récentes d'abord). */
    List<Location> findByClientId(int clientId);

    Optional<Location> findById(int id);

    /** Transactionnelle : lit la location en posant un verrou de ligne (FOR UPDATE). */
    Optional<Location> findByIdForUpdate(Connection connexion, int id);

    /**
     * Transactionnelle : vrai s'il existe une location non annulée du même véhicule
     * dont la période chevauche [debut, fin[, c'est-à-dire :
     * existante.debut &lt; fin ET existante.fin &gt; debut.
     * excludeLocationId = 0 à la création, l'identifiant de la location en cours de modification sinon.
     */
    boolean existeChevauchement(Connection connexion, int vehiculeId, LocalDate debut, LocalDate fin,
            int excludeLocationId);

    /** Transactionnelle : insère la location et renvoie l'identifiant généré. */
    int insert(Connection connexion, Location location);

    /** Transactionnelle : met à jour client, véhicule, dates, prix et statut. */
    boolean update(Connection connexion, Location location);

    /** Change uniquement le statut (annulation, confirmation, clôture). */
    boolean updateStatut(int id, StatutLocation statut);

    /** Nombre de locations (tous statuts) d'un véhicule : sert à bloquer sa suppression. */
    int countByVehicule(int vehiculeId);

    /** Nombre de locations (tous statuts) d'un client : sert à bloquer sa suppression. */
    int countByClient(int clientId);
}