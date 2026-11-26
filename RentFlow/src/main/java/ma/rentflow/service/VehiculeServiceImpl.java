package ma.rentflow.service;

import java.util.List;
import ma.rentflow.dao.VehiculeDAO;
import ma.rentflow.model.Vehicule;

/** Validation des donnees avant l'appel au DAO. */
public class VehiculeServiceImpl implements VehiculeService {
    private final VehiculeDAO vehiculeDAO;

    public VehiculeServiceImpl(VehiculeDAO vehiculeDAO) {
        if (vehiculeDAO == null) {
            throw new IllegalArgumentException("VehiculeDAO ne doit pas etre null.");
        }
        this.vehiculeDAO = vehiculeDAO;
    }

    @Override
    public boolean ajouterVehicule(Vehicule vehicule) {
        validerVehicule(vehicule);
        return vehiculeDAO.ajouter(vehicule);
    }

    @Override
    public boolean modifierVehicule(Vehicule vehicule) {
        validerVehicule(vehicule);
        if (vehicule.getId() <= 0) throw new IllegalArgumentException("ID vehicule invalide.");
        return vehiculeDAO.modifier(vehicule);
    }

    @Override
    public boolean supprimerVehicule(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID vehicule invalide.");
        return vehiculeDAO.supprimer(id);
    }

    @Override
    public Vehicule chercherParId(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID vehicule invalide.");
        return vehiculeDAO.findById(id);
    }

    @Override
    public List<Vehicule> listerVehicules() {
        return vehiculeDAO.findAll();
    }

    @Override
    public List<Vehicule> rechercherVehicules(String motCle) {
        if (motCle == null || motCle.trim().isEmpty()) return vehiculeDAO.findAll();
        return vehiculeDAO.rechercher(motCle.trim());
    }

    @Override
    public List<Vehicule> filtrerParCategorie(int categorieId) {
        if (categorieId <= 0) throw new IllegalArgumentException("Categorie invalide.");
        return vehiculeDAO.filtrerParCategorie(categorieId);
    }

    private void validerVehicule(Vehicule v) {
        if (v == null) throw new IllegalArgumentException("Vehicule obligatoire.");
        if (vide(v.getMarque())) throw new IllegalArgumentException("La marque est obligatoire.");
        if (vide(v.getModele())) throw new IllegalArgumentException("Le modele est obligatoire.");
        if (vide(v.getImmatriculation())) throw new IllegalArgumentException("L'immatriculation est obligatoire.");
        if (v.getCategorieId() <= 0) throw new IllegalArgumentException("Veuillez choisir une categorie.");
        if (v.getPrixJournalier() <= 0) throw new IllegalArgumentException("Le prix journalier doit etre positif.");
        String statut = v.getStatut();
        if (!"DISPONIBLE".equals(statut) && !"LOUE".equals(statut) && !"MAINTENANCE".equals(statut)) {
            throw new IllegalArgumentException("Statut invalide: DISPONIBLE, LOUE ou MAINTENANCE.");
        }
    }

    private boolean vide(String valeur) {
        return valeur == null || valeur.trim().isEmpty();
    }
}
