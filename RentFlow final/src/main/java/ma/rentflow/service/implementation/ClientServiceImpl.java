
package ma.rentflow.service.implementation;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import ma.rentflow.dao.implementation.ClientDAOImpl;
import ma.rentflow.dao.implementation.LocationDAOImpl;
import ma.rentflow.dao.implementation.UtilisateurDAOImpl;
import ma.rentflow.dao.interfaces.ClientDAO;
import ma.rentflow.dao.interfaces.LocationDAO;
import ma.rentflow.dao.interfaces.UtilisateurDAO;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.modele.enumeration.Role;
import ma.rentflow.service.interfaces.ClientService;
import ma.rentflow.util.PasswordUtil;
import ma.rentflow.util.ValidationUtil;

public class ClientServiceImpl implements ClientService {

    private final ClientDAO clientDAO;
    private final UtilisateurDAO utilisateurDAO;
    private final LocationDAO locationDAO;
    private final TransactionHelper transactionHelper;

    public ClientServiceImpl() {
        this(new ClientDAOImpl(), new UtilisateurDAOImpl(), new LocationDAOImpl());
    }

    public ClientServiceImpl(ClientDAO clientDAO, UtilisateurDAO utilisateurDAO) {
        this(clientDAO, utilisateurDAO, new LocationDAOImpl());
    }

    public ClientServiceImpl(
            ClientDAO clientDAO,
            UtilisateurDAO utilisateurDAO,
            LocationDAO locationDAO) {

        this.clientDAO = clientDAO;
        this.utilisateurDAO = utilisateurDAO;
        this.locationDAO = locationDAO;
        this.transactionHelper = new TransactionHelper();
    }

    @Override
    public List<Client> rechercher(String motCle) {
        return clientDAO.rechercher(ValidationUtil.nettoyer(motCle));
    }

    @Override
    public Optional<Client> trouverParId(int id) {
        if (id <= 0) {
            return Optional.empty();
        }
        return clientDAO.findById(id);
    }

    @Override
    public Optional<Client> trouverParUtilisateurId(int utilisateurId) {
        if (utilisateurId <= 0) {
            return Optional.empty();
        }
        return clientDAO.findByUtilisateurId(utilisateurId);
    }

    @Override
    public int creer(Client client, String motDePasseInitial)
            throws BusinessException {

        validerClient(client);

        if (!ValidationUtil.motDePasseConforme(motDePasseInitial)) {
            throw new BusinessException(
                    "Le mot de passe doit contenir entre 8 et 128 caractères, "
                    + "avec une minuscule, une majuscule et un chiffre.");
        }

        String email = client.getEmail().trim().toLowerCase(Locale.ROOT);
        String numeroPermis = client.getNumeroPermis().trim();

        if (utilisateurDAO.existsByEmail(email, 0)
                || clientDAO.existsByEmail(email, 0)) {
            throw new BusinessException(
                    "Cette adresse email est déjà utilisée.");
        }

        if (clientDAO.existsByNumeroPermis(numeroPermis, 0)) {
            throw new BusinessException(
                    "Ce numéro de permis est déjà utilisé.");
        }

        String hash = PasswordUtil.hasher(motDePasseInitial);

        return transactionHelper.executer(connexion -> {
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setEmail(email);
            utilisateur.setMotDePasseHash(hash);
            utilisateur.setRole(Role.CLIENT);
            utilisateur.setActif(true);

            int utilisateurId = utilisateurDAO.insert(connexion, utilisateur);

            client.setEmail(email);
            client.setNumeroPermis(numeroPermis);
            client.setUtilisateurId(utilisateurId);

            return clientDAO.insert(connexion, client);
        });
    }

    @Override
    public void modifier(Client client) throws BusinessException {
        if (client == null || client.getId() <= 0) {
            throw new BusinessException("Client invalide.");
        }

        Client existant = clientDAO.findById(client.getId())
                .orElseThrow(() ->
                        new BusinessException("Client introuvable."));

        client.setUtilisateurId(existant.getUtilisateurId());
        modifierDansTransaction(client);
    }

    @Override
    public void modifierProfil(int utilisateurId, Client donnees)
            throws BusinessException {

        if (utilisateurId <= 0 || donnees == null) {
            throw new BusinessException(
                    "Informations du profil invalides.");
        }

        Client existant = clientDAO.findByUtilisateurId(utilisateurId)
                .orElseThrow(() ->
                        new BusinessException("Profil client introuvable."));

        donnees.setId(existant.getId());
        donnees.setUtilisateurId(utilisateurId);

        modifierDansTransaction(donnees);
    }

    private void modifierDansTransaction(Client client)
            throws BusinessException {

        validerClient(client);

        String email = client.getEmail().trim().toLowerCase(Locale.ROOT);
        String numeroPermis = client.getNumeroPermis().trim();

        if (utilisateurDAO.existsByEmail(email, client.getUtilisateurId())
                || clientDAO.existsByEmail(email, client.getId())) {
            throw new BusinessException(
                    "Cette adresse email est déjà utilisée.");
        }

        if (clientDAO.existsByNumeroPermis(numeroPermis, client.getId())) {
            throw new BusinessException(
                    "Ce numéro de permis est déjà utilisé.");
        }

        transactionHelper.executer(connexion -> {
            boolean emailModifie = utilisateurDAO.updateEmail(
                    connexion, client.getUtilisateurId(), email);

            if (!emailModifie) {
                throw new BusinessException(
                        "Compte utilisateur introuvable.");
            }

            client.setEmail(email);
            client.setNumeroPermis(numeroPermis);

            if (!clientDAO.update(connexion, client)) {
                throw new BusinessException(
                        "La modification du client a échoué.");
            }

            return null;
        });
    }

    @Override
    public void supprimer(int id) throws BusinessException {
        if (id <= 0) {
            throw new BusinessException(
                    "Identifiant client invalide.");
        }

        Client client = clientDAO.findById(id)
                .orElseThrow(() ->
                        new BusinessException("Client introuvable."));

        if (locationDAO.countByClient(id) > 0) {
            throw new BusinessException(
                    "Impossible de supprimer ce client : "
                    + "il possède des locations enregistrées.");
        }

        transactionHelper.executer(connexion -> {
            if (!clientDAO.delete(connexion, id)) {
                throw new BusinessException(
                        "La suppression du client a échoué.");
            }

            if (!utilisateurDAO.delete(connexion, client.getUtilisateurId())) {
                throw new BusinessException(
                        "La suppression du compte utilisateur a échoué.");
            }

            return null;
        });
    }

    private void validerClient(Client client) throws BusinessException {
        if (client == null) {
            throw new BusinessException(
                    "Les informations du client sont obligatoires.");
        }

        if (ValidationUtil.estVide(client.getNom())
                || ValidationUtil.estVide(client.getPrenom())) {
            throw new BusinessException(
                    "Le nom et le prénom sont obligatoires.");
        }

        if (ValidationUtil.estVide(client.getEmail())
                || !ValidationUtil.emailValide(client.getEmail().trim())) {
            throw new BusinessException("Adresse email invalide.");
        }

        if (!ValidationUtil.estVide(client.getTelephone())
                && !ValidationUtil.telephoneValide(client.getTelephone())) {
            throw new BusinessException("Numéro de téléphone invalide.");
        }

        if (ValidationUtil.estVide(client.getNumeroPermis())) {
            throw new BusinessException(
                    "Le numéro de permis est obligatoire.");
        }
    }
}
