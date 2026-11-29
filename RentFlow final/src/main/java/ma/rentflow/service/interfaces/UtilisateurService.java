package ma.rentflow.service.interfaces;

import java.util.Optional;

import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Utilisateur;

/** Authentification et gestion des mots de passe. */
public interface UtilisateurService {

    /**
     * Authentifie un utilisateur.
     * <ul>
     * <li>Email et mot de passe obligatoires.</li>
     * <li>En cas d'email inconnu, de mot de passe faux ou de compte désactivé, le message est
     * toujours le même ("Email ou mot de passe incorrect.") pour ne pas révéler quels comptes
     * existent.</li>
     * </ul>
     *
     * @return le compte authentifié, avec le hash du mot de passe mis à null
     * @throws BusinessException identifiants invalides
     */
    Utilisateur authentifier(String email, String motDePasse) throws BusinessException;

    /** Compte par identifiant (hash mis à null). */
    Optional<Utilisateur> trouverParId(int id);

    /**
     * Change le mot de passe d'un compte.
     * <ul>
     * <li>L'ancien mot de passe doit être correct.</li>
     * <li>Nouveau mot de passe : au moins 8 caractères, avec une minuscule, une majuscule
     * et un chiffre.</li>
     * <li>Le nouveau mot de passe doit être identique à sa confirmation et différent de l'ancien.</li>
     * </ul>
     *
     * @throws BusinessException une des règles ci-dessus n'est pas respectée
     */
    void changerMotDePasse(int utilisateurId, String ancienMotDePasse, String nouveauMotDePasse,
            String confirmation) throws BusinessException;
}