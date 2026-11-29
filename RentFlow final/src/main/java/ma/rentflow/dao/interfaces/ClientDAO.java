package ma.rentflow.dao.interfaces;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

import ma.rentflow.modele.Client;

/** Accès aux données des clients (table clients). */
public interface ClientDAO {

    /**
     * Clients triés par nom. Si motCle n'est ni null ni vide, filtre sur
     * nom, prénom, email, téléphone ou numéro de permis.
     */
    List<Client> rechercher(String motCle);

    Optional<Client> findById(int id);

    /** Fiche client du compte donné (vide pour un ADMIN). */
    Optional<Client> findByUtilisateurId(int utilisateurId);

    /** Vrai si un autre client a déjà cet email (excludeId = 0 à la création). */
    boolean existsByEmail(String email, int excludeId);

    /** Vrai si un autre client a déjà ce numéro de permis (excludeId = 0 à la création). */
    boolean existsByNumeroPermis(String numeroPermis, int excludeId);

    /** Transactionnelle : insère la fiche client (utilisateurId déjà renseigné). */
    int insert(Connection connexion, Client client);

    /** Transactionnelle : met à jour les informations du client. */
    boolean update(Connection connexion, Client client);

    /** Transactionnelle : supprime la fiche client. */
    boolean delete(Connection connexion, int id);
}