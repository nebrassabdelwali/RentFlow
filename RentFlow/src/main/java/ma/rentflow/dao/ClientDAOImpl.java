package ma.rentflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ma.rentflow.configuration.ConnexionBD;
import ma.rentflow.modele.Client;

public class ClientDAOImpl implements ClientDAO {

    @Override
    public List<Client> trouverTous() throws SQLException {

        List<Client> clients = new ArrayList<>();

        String sql = "SELECT * FROM clients ORDER BY id DESC";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clients.add(convertirClient(rs));
            }
        }

        return clients;
    }

    @Override
    public Client trouverParId(long id) throws SQLException {

        try (Connection cn = ConnexionBD.getConnection()) {
            return trouverParId(cn, id);
        }
    }

    @Override
    public Client trouverParId(Connection cn, long id)
            throws SQLException {

        String sql = "SELECT * FROM clients WHERE id = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirClient(rs);
                }
            }
        }

        return null;
    }

    @Override
    public Client trouverParEmail(String email) throws SQLException {

        try (Connection cn = ConnexionBD.getConnection()) {
            return trouverParEmail(cn, email);
        }
    }

    @Override
    public Client trouverParEmail(Connection cn, String email)
            throws SQLException {

        String sql = "SELECT * FROM clients WHERE email = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirClient(rs);
                }
            }
        }

        return null;
    }

    @Override
    public List<Client> rechercher(String motCle)
            throws SQLException {

        List<Client> clients = new ArrayList<>();

        String sql = "SELECT * FROM clients "
                + "WHERE nom LIKE ? OR prenom LIKE ? "
                + "OR email LIKE ? ORDER BY id DESC";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String recherche = "%" + echapperLike(motCle.trim()) + "%";

            ps.setString(1, recherche);
            ps.setString(2, recherche);
            ps.setString(3, recherche);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clients.add(convertirClient(rs));
                }
            }
        }

        return clients;
    }

    @Override
    public boolean ajouter(Client client) throws SQLException {

        try (Connection cn = ConnexionBD.getConnection()) {
            return ajouter(cn, client);
        }
    }

    @Override
    public boolean ajouter(Connection cn, Client client)
            throws SQLException {

        String sql = "INSERT INTO clients "
                + "(nom, prenom, email, telephone, adresse) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = cn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            remplirStatement(ps, client);

            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        client.setId(rs.getLong(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean modifier(Client client) throws SQLException {

        try (Connection cn = ConnexionBD.getConnection()) {
            return modifier(cn, client);
        }
    }

    @Override
    public boolean modifier(Connection cn, Client client)
            throws SQLException {

        String sql = "UPDATE clients SET "
                + "nom = ?, prenom = ?, email = ?, "
                + "telephone = ?, adresse = ? WHERE id = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            remplirStatement(ps, client);
            ps.setLong(6, client.getId());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(long id) throws SQLException {

        try (Connection cn = ConnexionBD.getConnection()) {
            return supprimer(cn, id);
        }
    }

    @Override
    public boolean supprimer(Connection cn, long id)
            throws SQLException {

        String sql = "DELETE FROM clients WHERE id = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int compterClients() throws SQLException {

        String sql = "SELECT COUNT(*) FROM clients";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Les caractères % et _ saisis sont cherchés tels quels
    private String echapperLike(String texte) {

        return texte.replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
    }

    private Client convertirClient(ResultSet rs)
            throws SQLException {

        Client c = new Client();

        c.setId(rs.getLong("id"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        c.setAdresse(rs.getString("adresse"));
        c.setDateInscription(rs.getTimestamp("date_inscription"));

        return c;
    }

    private void remplirStatement(PreparedStatement ps, Client c)
            throws SQLException {

        ps.setString(1, c.getNom());
        ps.setString(2, c.getPrenom());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getTelephone());
        ps.setString(5, c.getAdresse());
    }
}
