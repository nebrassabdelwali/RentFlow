package ma.rentflow.service;

import java.util.List;
import ma.rentflow.model.Vehicule;

/** Services metier pour la gestion des vehicules. */
public interface VehiculeService {
    boolean ajouterVehicule(Vehicule vehicule);
    boolean modifierVehicule(Vehicule vehicule);
    boolean supprimerVehicule(int id);
    Vehicule chercherParId(int id);
    List<Vehicule> listerVehicules();
    List<Vehicule> rechercherVehicules(String motCle);
    List<Vehicule> filtrerParCategorie(int categorieId);
}
