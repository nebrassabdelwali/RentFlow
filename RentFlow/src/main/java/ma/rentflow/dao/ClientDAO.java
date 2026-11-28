package ma.rentflow.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import ma.rentflow.modele.Client;

public interface ClientDAO {

    List<Client> trouverTous() throws SQLException;

    Client trouverParId(long id) throws SQLException;

    Client trouverParEmail(String email) throws SQLException;

    List<Client> rechercher(String motCle) throws SQLException;

    boolean ajouter(Client client) throws SQLException;

    boolean modifier(Client client) throws SQLException;

    boolean supprimer(long id) throws SQLException;

    int compterClients() throws SQLException;

    // Variantes qui utilisent la connexion d'une transaction en cours

    Client trouverParId(Connection cn, long id) throws SQLException;

    Client trouverParEmail(Connection cn, String email)
            throws SQLException;

    boolean ajouter(Connection cn, Client client) throws SQLException;

    boolean modifier(Connection cn, Client client) throws SQLException;

    boolean supprimer(Connection cn, long id) throws SQLException;
}
