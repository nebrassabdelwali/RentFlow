package ma.rentflow.dao;

import java.util.List;
import ma.rentflow.model.Vehicule;

public interface VehiculeDAO {
    boolean ajouter(Vehicule vehicule);
    boolean modifier(Vehicule vehicule);
    boolean supprimer(int id);
    Vehicule findById(int id);
    List<Vehicule> findAll();
    List<Vehicule> rechercher(String motCle);
    List<Vehicule> filtrerParCategorie(int categorieId);
}
