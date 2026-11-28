package ma.rentflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ma.rentflow.configuration.ConnexionBD;
import ma.rentflow.modele.Role;
import ma.rentflow.modele.Utilisateur;

public class UtilisateurDAOImpl implements UtilisateurDAO {

    @Override
    public Utilisateur trouverParEmail(String email)
            throws SQLException {

        try (Connection cn = ConnexionBD.getConnection()) {
            return trouverParEmail(cn, email);
        }
    }

    @Override
    public Utilisateur trouverParEmail(Connection cn, String email)
            throws SQLException {

        String sql = "SELECT * FROM utilisateurs WHERE email = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirUtilisateur(rs);
                }
            }
        }

        return null;
    }

    @Override
    public Utilisateur trouverParId(long id)
            throws SQLException {

        String sql = "SELECT * FROM utilisateurs WHERE id = ?";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirUtilisateur(rs);
                }
            }
        }

        return null;
    }

    @Override
    public boolean ajouter(Utilisateur utilisateur)
            throws SQLException {

        try (Connection cn = ConnexionBD.getConnection()) {
            return ajouter(cn, utilisateur);
        }
    }

    @Override
    public boolean ajouter(Connection cn, Utilisateur utilisateur)
            throws SQLException {

        String sql = "INSERT INTO utilisateurs "
                + "(nom, prenom, email, mot_de_passe, role, client_id, actif) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            remplirStatement(ps, utilisateur);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Utilisateur utilisateur)
            throws SQLException {

        String sql = "UPDATE utilisateurs SET "
                + "nom = ?, prenom = ?, email = ?, "
                + "mot_de_passe = ?, role = ?, client_id = ?, actif = ? "
                + "WHERE id = ?";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            remplirStatement(ps, utilisateur);
            ps.setLong(8, utilisateur.getId());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(long id)
            throws SQLException {

        String sql = "DELETE FROM utilisateurs WHERE id = ?";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int compterUtilisateurs() throws SQLException {

        String sql = "SELECT COUNT(*) FROM utilisateurs";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;
        }
    }

    @Override
    public int compterParRole(Role role) throws SQLException {

        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE role = ?";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, role.name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }

                return 0;
            }
        }
    }

    @Override
    public int compterParEtat(boolean actif) throws SQLException {

        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE actif = ?";

        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setBoolean(1, actif);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }

                return 0;
            }
        }
    }

    @Override
    public boolean modifierIdentiteParClientId(Connection cn,
            long clientId, String nom, String prenom, String email)
            throws SQLException {

        String sql = "UPDATE utilisateurs SET "
                + "nom = ?, prenom = ?, email = ? "
                + "WHERE client_id = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, email);
            ps.setLong(4, clientId);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean changerMotDePasseParClientId(Connection cn,
            long clientId, String motDePasseHache)
            throws SQLException {

        String sql = "UPDATE utilisateurs SET mot_de_passe = ? "
                + "WHERE client_id = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, motDePasseHache);
            ps.setLong(2, clientId);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimerParClientId(Connection cn, long clientId)
            throws SQLException {

        String sql = "DELETE FROM utilisateurs WHERE client_id = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, clientId);

            return ps.executeUpdate() > 0;
        }
    }

    private Utilisateur convertirUtilisateur(ResultSet rs)
            throws SQLException {

        Utilisateur u = new Utilisateur();

        u.setId(rs.getLong("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setRole(Role.valueOf(rs.getString("role")));

        long clientId = rs.getLong("client_id");

        if (rs.wasNull()) {
            u.setClientId(null);
        } else {
            u.setClientId(clientId);
        }

        u.setActif(rs.getBoolean("actif"));
        u.setDateCreation(rs.getTimestamp("date_creation"));

        return u;
    }

    private void remplirStatement(
            PreparedStatement ps,
            Utilisateur u) throws SQLException {

        ps.setString(1, u.getNom());
        ps.setString(2, u.getPrenom());
        ps.setString(3, u.getEmail());
        ps.setString(4, u.getMotDePasse());
        ps.setString(5, u.getRole().name());

        if (u.getClientId() == null) {
            ps.setNull(6, java.sql.Types.BIGINT);
        } else {
            ps.setLong(6, u.getClientId());
        }

        ps.setBoolean(7, u.isActif());
    }
}
