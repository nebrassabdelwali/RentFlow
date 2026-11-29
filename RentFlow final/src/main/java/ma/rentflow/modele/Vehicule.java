package ma.rentflow.modele;

import java.io.Serializable;
import java.math.BigDecimal;

import ma.rentflow.modele.enumeration.StatutVehicule;

/** Véhicule du parc (table vehicules). */
public class Vehicule implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Image utilisée quand aucune photo n'est renseignée. */
    public static final String PHOTO_PAR_DEFAUT = "images/vehicules/default.svg";

    private int id;
    private int categorieId;
    private String marque;
    private String modele;
    private String immatriculation;
    private BigDecimal prixJournalier;
    private String description;
    private String photo;
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;

    /** Affichage : nom de la catégorie (jointure). */
    private String categorieNom;

    public Vehicule() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCategorieId() {
        return categorieId;
    }

    public void setCategorieId(int categorieId) {
        this.categorieId = categorieId;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public BigDecimal getPrixJournalier() {
        return prixJournalier;
    }

    public void setPrixJournalier(BigDecimal prixJournalier) {
        this.prixJournalier = prixJournalier;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /** Chemin de la photo, ou l'image par défaut si aucune photo n'est définie. */
    public String getPhoto() {
        return (photo == null || photo.trim().isEmpty()) ? PHOTO_PAR_DEFAUT : photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public StatutVehicule getStatut() {
        return statut;
    }

    public void setStatut(StatutVehicule statut) {
        this.statut = statut;
    }

    public String getCategorieNom() {
        return categorieNom;
    }

    public void setCategorieNom(String categorieNom) {
        this.categorieNom = categorieNom;
    }

    /** Marque et modèle, pour l'affichage (ex. "Dacia Sandero"). */
    public String getLibelle() {
        String ma = marque == null ? "" : marque;
        String mo = modele == null ? "" : modele;
        return (ma + " " + mo).trim();
    }

    @Override
    public String toString() {
        return "Vehicule{id=" + id + ", " + getLibelle() + ", " + immatriculation + "}";
    }
}