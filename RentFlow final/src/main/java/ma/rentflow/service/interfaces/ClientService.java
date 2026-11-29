package ma.rentflow.service.interfaces;

import java.util.List;
import java.util.Optional;

import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Client;

/** Gestion des clients et de leurs comptes de connexion. */
public interface ClientService {

    /** Clients triés par nom ; motCle null ou vide = tous. */
    List<Client> rechercher(String motCle);

    Optional<Client> trouverParId(int id);

    /** Fiche client rattachée à un compte (vide pour un administrateur). */
    Optional<Client> trouverParUtilisateurId(int utilisateurId);

    /**
     * Crée la fiche client ET son compte de connexion dans une seule transaction.
     * Règles : nom et prénom obligatoires (80 caractères au plus) ; email valide, unique
     * parmi les clients et les comptes ; téléphone valide (8 à 15 chiffres, "+", espaces,
     * points et tirets tolérés) ; numéro de permis obligatoire (30 caractères au plus) et unique ;
     * adresse facultative (255 caractères au plus) ; mot de passe initial conforme à la
     * politique (8 caractères minimum, minuscule, majuscule, chiffre). Le compte est créé
     * avec le rôle CLIENT, actif, et l'email du client comme identifiant de connexion.
     *
     * @return l'identifiant du client créé
     * @throws BusinessException règle non respectée
     */
    int creer(Client client, String motDePasseInitial) throws BusinessException;

    /**
     * Modifie la fiche d'un client (administrateur). L'email de connexion du compte
     * est modifié dans la même transaction. Mêmes règles que la création, sans mot de passe.
     *
     * @throws BusinessException client introuvable ou règle non respectée
     */
    void modifier(Client client) throws BusinessException;

    /**
     * Modification du profil par le client lui-même. Seuls nom, prénom, téléphone et
     * adresse sont pris en compte : l'email (identifiant de connexion) et le numéro de
     * permis ne changent que par l'administrateur.
     *
     * @param utilisateurId identifiant du compte pris dans la SESSION (jamais d'un formulaire)
     * @throws BusinessException profil introuvable ou règle non respectée
     */
    void modifierProfil(int utilisateurId, Client donnees) throws BusinessException;

    /**
     * Supprime le client et son compte dans une seule transaction.
     *
     * @throws BusinessException client introuvable ou ayant déjà des locations
     */
    void supprimer(int id) throws BusinessException;
}