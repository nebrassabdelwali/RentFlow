package ma.rentflow.dao.interfaces;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

import ma.rentflow.modele.Paiement;

/** Accès aux données des paiements (table paiements). */
public interface PaiementDAO {

    /** Tous les paiements (les plus récents d'abord), avec nom du client et véhicule. */
    List<Paiement> findAll();

    /** Paiements d'une location (les plus récents d'abord). */
    List<Paiement> findByLocationId(int locationId);

    /** Paiements de toutes les locations d'un client (les plus récents d'abord). */
    List<Paiement> findByClientId(int clientId);

    /** Transactionnelle : somme des paiements VALIDE d'une location (0 s'il n'y en a pas). */
    BigDecimal sommeValideParLocation(Connection connexion, int locationId);

    /** Transactionnelle : insère le paiement et renvoie l'identifiant généré. */
    int insert(Connection connexion, Paiement paiement);
}