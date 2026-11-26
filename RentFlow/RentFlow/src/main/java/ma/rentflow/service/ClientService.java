
package ma.rentflow.service;

import java.sql.SQLException;
import java.util.List;

import ma.rentflow.dao.ClientDAO;
import ma.rentflow.dao.ClientDAOImpl;
import ma.rentflow.modele.Client;

public class ClientService {

    private final ClientDAO clientDAO;

    public ClientService() {
        this.clientDAO = new ClientDAOImpl();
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

    // Rechercher des clients
    public List<Client> rechercher(String motCle)
            throws SQLException {

        if (motCle == null || motCle.isBlank()) {
            return clientDAO.trouverTous();
        }

        return clientDAO.rechercher(motCle.trim());
    }

    // Ajouter un client
    public boolean ajouterClient(Client client)
            throws SQLException {

        if (client == null
                || client.getNom() == null
                || client.getNom().isBlank()
                || client.getPrenom() == null
                || client.getPrenom().isBlank()
                || client.getEmail() == null
                || client.getEmail().isBlank()) {

            return false;
        }

        String email = client.getEmail().trim();

        if (clientDAO.trouverParEmail(email) != null) {
            return false;
        }

        client.setNom(client.getNom().trim());
        client.setPrenom(client.getPrenom().trim());
        client.setEmail(email);

        return clientDAO.ajouter(client);
    }

    // Modifier un client
    public boolean modifierClient(Client client)
            throws SQLException {

        if (client == null
                || client.getId() <= 0
                || client.getNom() == null
                || client.getNom().isBlank()
                || client.getPrenom() == null
                || client.getPrenom().isBlank()
                || client.getEmail() == null
                || client.getEmail().isBlank()) {

            return false;
        }

        Client existant = clientDAO.trouverParId(client.getId());

        if (existant == null) {
            return false;
        }

        Client autre = clientDAO.trouverParEmail(
            client.getEmail().trim()
        );

        if (autre != null && autre.getId() != client.getId()) {
            return false;
        }

        client.setNom(client.getNom().trim());
        client.setPrenom(client.getPrenom().trim());
        client.setEmail(client.getEmail().trim());

        return clientDAO.modifier(client);
    }

    // Supprimer un client
    public boolean supprimerClient(long id)
            throws SQLException {

        if (id <= 0) {
            return false;
        }

        return clientDAO.supprimer(id);
    }
}
