package ma.rentflow.modele;

import java.io.Serializable;
import java.time.LocalDateTime;

import ma.rentflow.modele.enumeration.Role;

/**
 * Compte de connexion (table utilisateurs).
 * Le hash du mot de passe ne doit JAMAIS rester dans l'objet placé en session :
 * le service le met à null après l'authentification.
 */
public class Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String email;
    private String motDePasseHash;
    private Role role;
    private boolean actif = true;
    private LocalDateTime dateCreation;

    public Utilisateur() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isClient() {
        return role == Role.CLIENT;
    }

    /** Le hash n'apparaît volontairement jamais ici. */
    @Override
    public String toString() {
        return "Utilisateur{id=" + id + ", email=" + email + ", role=" + role + "}";
    }
}