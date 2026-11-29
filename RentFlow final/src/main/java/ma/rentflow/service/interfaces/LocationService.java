package ma.rentflow.service.interfaces;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.enumeration.StatutLocation;

/**
 * Gestion des locations.
 *
 * <p><b>Règle anti-chevauchement</b> : un véhicule ne peut jamais être loué sur des périodes
 * qui se chevauchent. Une période est [dateDebut, dateFin[ (le jour de retour est libre pour la
 * location suivante). Les locations ANNULEES sont ignorées. La vérification et l'écriture se font
 * dans une seule transaction, après verrouillage de la ligne du véhicule.</p>
 *
 * <p><b>Prix total</b> = nombre de jours (dateFin - dateDebut) x prix journalier du véhicule.
 * Il est toujours calculé par le Service ; la valeur éventuelle du champ prixTotal est ignorée.</p>
 *
 * <p><b>Règles de dates communes</b> : dates obligatoires, dateFin strictement après dateDebut,
 * durée de 90 jours au plus.</p>
 */
public interface LocationService {

    /**
     * Locations (les plus récentes d'abord). statut et motCle (client, marque, modèle,
     * immatriculation) sont facultatifs.
     */
    List<Location> rechercher(StatutLocation statut, String motCle);

    Optional<Location> trouverParId(int id);

    /** Historique complet d'un client (clientId pris dans la session). */
    List<Location> listerParClient(int clientId);

    /** Location d'un client ; vide si elle n'existe pas OU n'appartient pas à ce client. */
    Optional<Location> trouverPourClient(int locationId, int clientId);

    /**
     * Création par l'administrateur.
     * Règles : client existant ; véhicule existant et au statut DISPONIBLE ; statut initial
     * EN_ATTENTE ou CONFIRMEE ; dates conformes (voir plus haut, le passé est autorisé pour
     * enregistrer une location déjà effectuée) ; aucun chevauchement.
     *
     * @return l'identifiant généré
     * @throws BusinessException règle non respectée (dont "véhicule déjà loué sur cette période")
     */
    int creer(Location location) throws BusinessException;

    /**
     * Modification par l'administrateur (client, véhicule, dates, statut).
     * Règles : la location existe et est encore modifiable (EN_ATTENTE ou CONFIRMEE) ;
     * nouveau statut EN_ATTENTE, CONFIRMEE ou TERMINEE (l'annulation passe par annuler) ;
     * mêmes contrôles que la création, en ignorant la location elle-même pour le chevauchement ;
     * le prix total est recalculé.
     *
     * @throws BusinessException règle non respectée
     */
    void modifier(Location location) throws BusinessException;

    /**
     * Annulation par l'administrateur (statut ANNULEE, rien n'est supprimé).
     *
     * @throws BusinessException location introuvable ou non modifiable (déjà terminée ou annulée)
     */
    void annuler(int locationId) throws BusinessException;

    /**
     * Annulation par le client de SA location : propriété vérifiée, location modifiable,
     * et dateDebut strictement postérieure à aujourd'hui.
     *
     * @param clientId identifiant du client pris dans la SESSION
     * @throws BusinessException location introuvable (ou pas la sienne), non annulable
     */
    void annulerParClient(int locationId, int clientId) throws BusinessException;

    /**
     * Demande de réservation faite par un client pour lui-même : crée une location
     * EN_ATTENTE (l'administrateur la confirme ensuite). Mêmes contrôles que creer,
     * plus : dateDebut au plus tôt aujourd'hui.
     *
     * @param clientId identifiant du client pris dans la SESSION
     * @return l'identifiant de la location créée
     * @throws BusinessException règle non respectée
     */
    int reserver(int clientId, int vehiculeId, LocalDate dateDebut, LocalDate dateFin) throws BusinessException;
}