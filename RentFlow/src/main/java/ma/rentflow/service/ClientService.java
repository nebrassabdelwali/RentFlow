package ma.rentflow.service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import ma.rentflow.dao.ClientDAO;
import ma.rentflow.dao.ClientDAOImpl;
import ma.rentflow.dao.UtilisateurDAO;
import ma.rentflow.dao.UtilisateurDAOImpl;
import ma.rentflow.modele.Client;
import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.util.MetierException;
import ma.rentflow.util.MotDePasseUtil;
import ma.rentflow.util.Transaction;

public class ClientService {

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern TELEPHONE =
            Pattern.compile("^\\+?[0-9 ]{8,15}$");

    private static final String MESSAGE_EMAIL_PRIS =
            "Cet email est déjà utilisé par un autre compte.";

    private static final String MESSAGE_INTROUVABLE =
            "Client introuvable.";

    private final ClientDAO clientDAO;
    private final UtilisateurDAO utilisateurDAO;

    public ClientService() {
        this(new ClientDAOImpl(), new UtilisateurDAOImpl());
    }

    public ClientService(ClientDAO clientDAO,
                         UtilisateurDAO utilisateurDAO) {
        this.clientDAO = clientDAO;
        this.utilisateurDAO = utilisateurDAO;
    }

    // Afficher tous les clients
    public List<Client> listerClients() throws SQLException {
        return clientDAO.trouverTous();
    }

    // Rechercher un client par ID
    public Client trouverParId(long id) throws SQLException {

        if (id <= 0) {
            return null;
        }

        return clientDAO.trouverParId(id);
    }

    // Rechercher un client par email
    public Client trouverParEmail(String email)
            throws SQLException {

        if (email == null || email.isBlank()) {
            return null;
        }

        return clientDAO.trouverParEmail(email.trim());
    }

    // Rechercher des clients par nom, prénom ou email
    public List<Client> rechercher(String motCle)
            throws SQLException {

        if (motCle == null || motCle.isBlank()) {
            return clientDAO.trouverTous();
        }

        return clientDAO.rechercher(motCle.trim());
    }

    // Règles de validation : renvoie champ -> message (vide si tout est valide).
    // Si la création est fausse, un mot de passe vide veut dire « ne pas le changer ».
    public Map<String, String> valider(Client client,
                                       String motDePasse,
                                       boolean creation) {

        Map<String, String> erreurs = new LinkedHashMap<>();

        verifierTexte(erreurs, "nom", client.getNom(), "Le nom", 80);
        verifierTexte(erreurs, "prenom", client.getPrenom(),
                "Le prénom", 80);

        String email = client.getEmail();

        if (estVide(email)) {
            erreurs.put("email", "L'email est obligatoire.");
        } else if (email.trim().length() > 120
                || !EMAIL.matcher(email.trim()).matches()) {
            erreurs.put("email", "L'email n'est pas valide.");
        }

        String telephone = client.getTelephone();

        if (estVide(telephone)) {
            erreurs.put("telephone", "Le téléphone est obligatoire.");
        } else if (!TELEPHONE.matcher(telephone.trim()).matches()) {
            erreurs.put("telephone",
                    "Le téléphone doit contenir de 8 à 15 chiffres.");
        }

        if (estVide(client.getAdresse())) {
            erreurs.put("adresse", "L'adresse est obligatoire.");
        } else if (client.getAdresse().trim().length() > 255) {
            erreurs.put("adresse",
                    "L'adresse ne doit pas dépasser 255 caractères.");
        }

        boolean motDePasseSaisi =
                motDePasse != null && !motDePasse.isEmpty();

        if (creation && !motDePasseSaisi) {
            erreurs.put("motDePasse", "Le mot de passe est obligatoire.");
        } else if (motDePasseSaisi && !motDePasseSolide(motDePasse)) {
            erreurs.put("motDePasse",
                    "Le mot de passe doit contenir de 8 à 100 caractères, "
                    + "avec au moins une lettre et un chiffre.");
        }

        return erreurs;
    }

    // Ajouter un client ET son compte de connexion (rôle CLIENT)
    // dans une seule transaction.
    public void ajouterClient(Client client, String motDePasse)
            throws SQLException, MetierException {

        exigerValide(client, motDePasse, true);
        normaliser(client);

        String hash = MotDePasseUtil.hasher(motDePasse);

        try {
            Transaction.executer(cn -> {

                if (clientDAO.trouverParEmail(cn, client.getEmail()) != null
                        || utilisateurDAO.trouverParEmail(
                                cn, client.getEmail()) != null) {
                    throw new MetierException(MESSAGE_EMAIL_PRIS);
                }

                clientDAO.ajouter(cn, client);
                utilisateurDAO.ajouter(cn,
                        creerCompte(client, hash));

                return null;
            });

        } catch (SQLIntegrityConstraintViolationException e) {
            // deux créations simultanées avec le même email
            throw new MetierException(MESSAGE_EMAIL_PRIS, e);
        }
    }

    // Modifier le client et son compte ; le mot de passe change seulement
    // s'il est renseigné. Un client sans compte en reçoit un si on
    // renseigne un mot de passe.
    public void modifierClient(Client client, String nouveauMotDePasse)
            throws SQLException, MetierException {

        exigerValide(client, nouveauMotDePasse, false);
        normaliser(client);

        boolean changerMotDePasse =
                nouveauMotDePasse != null && !nouveauMotDePasse.isEmpty();

        String hash = changerMotDePasse
                ? MotDePasseUtil.hasher(nouveauMotDePasse)
                : null;

        try {
            Transaction.executer(cn -> {

                if (clientDAO.trouverParId(cn, client.getId()) == null) {
                    throw new MetierException(MESSAGE_INTROUVABLE);
                }

                Client autreClient =
                        clientDAO.trouverParEmail(cn, client.getEmail());

                Utilisateur autreCompte =
                        utilisateurDAO.trouverParEmail(
                                cn, client.getEmail());

                boolean emailPrisParClient = autreClient != null
                        && autreClient.getId() != client.getId();

                boolean emailPrisParCompte = autreCompte != null
                        && (autreCompte.getClientId() == null
                            || autreCompte.getClientId()
                                != client.getId());

                if (emailPrisParClient || emailPrisParCompte) {
                    throw new MetierException(MESSAGE_EMAIL_PRIS);
                }

                clientDAO.modifier(cn, client);

                boolean compteExiste =
                        utilisateurDAO.modifierIdentiteParClientId(
                                cn, client.getId(), client.getNom(),
                                client.getPrenom(), client.getEmail());

                if (changerMotDePasse) {
                    if (compteExiste) {
                        utilisateurDAO.changerMotDePasseParClientId(
                                cn, client.getId(), hash);
                    } else {
                        utilisateurDAO.ajouter(cn,
                                creerCompte(client, hash));
                    }
                }

                return null;
            });

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new MetierException(MESSAGE_EMAIL_PRIS, e);
        }
    }

    // Supprimer le compte puis le client dans une seule transaction
    public void supprimerClient(long id)
            throws SQLException, MetierException {

        try {
            Transaction.executer(cn -> {

                if (clientDAO.trouverParId(cn, id) == null) {
                    throw new MetierException(MESSAGE_INTROUVABLE);
                }

                utilisateurDAO.supprimerParClientId(cn, id);
                clientDAO.supprimer(cn, id);

                return null;
            });

        } catch (SQLIntegrityConstraintViolationException e) {
            // une table d'un autre module (locations...) référence ce client
            throw new MetierException(
                    "Ce client a des locations enregistrées : "
                    + "il ne peut pas être supprimé.", e);
        }
    }

    private Utilisateur creerCompte(Client client, String hash) {

        Utilisateur compte = new Utilisateur();

        compte.setNom(client.getNom());
        compte.setPrenom(client.getPrenom());
        compte.setEmail(client.getEmail());
        compte.setMotDePasse(hash);
        compte.setRole(Role.CLIENT);
        compte.setClientId(client.getId());
        compte.setActif(true);

        return compte;
    }

    private void exigerValide(Client client, String motDePasse,
                              boolean creation) throws MetierException {

        Map<String, String> erreurs =
                valider(client, motDePasse, creation);

        if (!erreurs.isEmpty()) {
            throw new MetierException(
                    erreurs.values().iterator().next());
        }
    }

    private void normaliser(Client client) {

        client.setNom(client.getNom().trim());
        client.setPrenom(client.getPrenom().trim());
        client.setEmail(
                client.getEmail().trim().toLowerCase(Locale.ROOT));
        client.setTelephone(client.getTelephone().trim());
        client.setAdresse(client.getAdresse().trim());
    }

    private void verifierTexte(Map<String, String> erreurs,
                               String champ, String valeur,
                               String libelle, int max) {

        if (estVide(valeur)) {
            erreurs.put(champ, libelle + " est obligatoire.");
        } else if (valeur.trim().length() > max) {
            erreurs.put(champ, libelle + " ne doit pas dépasser "
                    + max + " caractères.");
        }
    }

    private boolean estVide(String valeur) {
        return valeur == null || valeur.trim().isEmpty();
    }

    private boolean motDePasseSolide(String motDePasse) {

        return motDePasse.length() >= 8
                && motDePasse.length() <= 100
                && motDePasse.chars().anyMatch(Character::isLetter)
                && motDePasse.chars().anyMatch(Character::isDigit);
    }
}
