package ma.rentflow.modele;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import ma.rentflow.modele.enumeration.MoyenPaiement;
import ma.rentflow.modele.enumeration.StatutPaiement;

/**
 * Enregistrement d'un paiement lié à une location (table paiements).
 * Simple écriture comptable : aucune donnée de carte, aucune transaction bancaire réelle.
 */
public class Paiement implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private int locationId;
    private BigDecimal montant;
    private LocalDateTime datePaiement;
    private MoyenPaiement moyen;
    private StatutPaiement statut = StatutPaiement.EN_ATTENTE;

    /** Affichage : nom complet du client de la location (jointure). */
    private String nomClient;
    /** Affichage : marque et modèle du véhicule de la location (jointure). */
    private String libelleVehicule;

    public Paiement() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDateTime datePaiement) {
        this.datePaiement = datePaiement;
    }

    public MoyenPaiement getMoyen() {
        return moyen;
    }

    public void setMoyen(MoyenPaiement moyen) {
        this.moyen = moyen;
    }

    public StatutPaiement getStatut() {
        return statut;
    }

    public void setStatut(StatutPaiement statut) {
        this.statut = statut;
    }

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }

    public String getLibelleVehicule() {
        return libelleVehicule;
    }

    public void setLibelleVehicule(String libelleVehicule) {
        this.libelleVehicule = libelleVehicule;
    }

    public String getDatePaiementFormatee() {
        return datePaiement == null ? "" : datePaiement.format(FORMAT_DATE_HEURE);
    }

    @Override
    public String toString() {
        return "Paiement{id=" + id + ", locationId=" + locationId + ", montant=" + montant + ", statut=" + statut + "}";
    }
}