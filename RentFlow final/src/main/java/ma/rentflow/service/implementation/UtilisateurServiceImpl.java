
package ma.rentflow.service.implementation;

import java.util.Optional;

import ma.rentflow.dao.implementation.UtilisateurDAOImpl;
import ma.rentflow.dao.interfaces.UtilisateurDAO;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.service.interfaces.UtilisateurService;
import ma.rentflow.util.PasswordUtil;

public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurDAO utilisateurDAO;

    public UtilisateurServiceImpl() {
        this(new UtilisateurDAOImpl());
    }

    public UtilisateurServiceImpl(UtilisateurDAO utilisateurDAO) {
        if (utilisateurDAO == null) {
            throw new IllegalArgumentException("Le DAO ne peut pas être null.");
        }
        this.utilisateurDAO = utilisateurDAO;
    }

    @Override
    public Utilisateur authentifier(String email, String motDePasse)
            throws BusinessException {

        if (email == null || email.isBlank()
                || motDePasse == null || motDePasse.isBlank()) {
            throw new BusinessException("Email ou mot de passe incorrect.");
        }

        Optional<Utilisateur> resultat =
                utilisateurDAO.findByEmail(email.trim());

        if (resultat.isEmpty()) {
            PasswordUtil.calculFactice();
            throw new BusinessException("Email ou mot de passe incorrect.");
        }

        Utilisateur utilisateur = resultat.get();

        String hash = utilisateur.getMotDePasseHash();

        if (hash == null || !PasswordUtil.verifier(motDePasse, hash)
                || !utilisateur.isActif()) {
            throw new BusinessException("Email ou mot de passe incorrect.");
        }

        // Ne jamais conserver le hash dans l'objet transmis à la session.
        utilisateur.setMotDePasseHash(null);

        return utilisateur;
    }

    @Override
    public Optional<Utilisateur> trouverParId(int id) {
        if (id <= 0) {
            return Optional.empty();
        }

        return utilisateurDAO.findById(id);
    }

    @Override
    public void changerMotDePasse(int utilisateurId,
            String ancienMotDePasse,
            String nouveauMotDePasse,
            String confirmation) throws BusinessException {

        if (utilisateurId <= 0) {
            throw new BusinessException("Utilisateur invalide.");
        }

        if (ancienMotDePasse == null || ancienMotDePasse.isBlank()) {
            throw new BusinessException("L'ancien mot de passe est obligatoire.");
        }

        if (nouveauMotDePasse == null || nouveauMotDePasse.length() < 8) {
            throw new BusinessException(
                    "Le nouveau mot de passe doit contenir au moins 8 caractères.");
        }

        if (!nouveauMotDePasse.matches(".*[a-z].*")
                || !nouveauMotDePasse.matches(".*[A-Z].*")
                || !nouveauMotDePasse.matches(".*[0-9].*")) {
            throw new BusinessException(
                    "Le mot de passe doit contenir une minuscule, une majuscule et un chiffre.");
        }

        if (!nouveauMotDePasse.equals(confirmation)) {
            throw new BusinessException(
                    "La confirmation du mot de passe ne correspond pas.");
        }

        if (ancienMotDePasse.equals(nouveauMotDePasse)) {
            throw new BusinessException(
                    "Le nouveau mot de passe doit être différent de l'ancien.");
        }

        Utilisateur utilisateur = utilisateurDAO.findById(utilisateurId)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable."));

        String ancienHash = utilisateur.getMotDePasseHash();

        if (ancienHash == null
                || !PasswordUtil.verifier(ancienMotDePasse, ancienHash)) {
            throw new BusinessException("L'ancien mot de passe est incorrect.");
        }

        String nouveauHash = PasswordUtil.hasher(nouveauMotDePasse);

        if (!utilisateurDAO.updateMotDePasse(utilisateurId, nouveauHash)) {
            throw new BusinessException(
                    "La modification du mot de passe a échoué.");
        }
    }
}
