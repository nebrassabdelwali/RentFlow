package ma.rentflow.model;

/** Entite correspondant a la table vehicules de RentFlow. */
public class Vehicule {
    private int id;
    private int categorieId;
    private String marque;
    private String modele;
    private String immatriculation;
    private double prixJournalier;
    private String statut;
    private String description;
    private String photo;

    public Vehicule() { }

    public Vehicule(int id, int categorieId, String marque, String modele,
                    String immatriculation, double prixJournalier, String statut,
                    String description, String photo) {
        this.id = id;
        this.categorieId = categorieId;
        this.marque = marque;
        this.modele = modele;
        this.immatriculation = immatriculation;
        this.prixJournalier = prixJournalier;
        this.statut = statut;
        this.description = description;
        this.photo = photo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCategorieId() { return categorieId; }
    public void setCategorieId(int categorieId) { this.categorieId = categorieId; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public double getPrixJournalier() { return prixJournalier; }
    public void setPrixJournalier(double prixJournalier) { this.prixJournalier = prixJournalier; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
}
