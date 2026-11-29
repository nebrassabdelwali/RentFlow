package ma.rentflow.modele;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import ma.rentflow.modele.enumeration.StatutLocation;

/**
 * Location d'un véhicule par un client (table locations).
 * La période occupée est [dateDebut, dateFin[ : le jour de retour est libre.
 */
public class Location implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private int clientId;
    private int vehiculeId;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private BigDecimal prixTotal;
    private StatutLocation statut = StatutLocation.EN_ATTENTE;
    private LocalDateTime dateCreation;

    /** Affichage : nom complet du client (jointure). */
    private String nomClient;
    /** Affichage : marque et modèle du véhicule (jointure). */
    private String libelleVehicule;
    /** Affichage : immatriculation du véhicule (jointure). */
    private String immatriculationVehicule;
    /** Affichage : somme des paiements VALIDE de cette location (calculée par le DAO). */
    private BigDecimal montantPaye = BigDecimal.ZERO;

    public Location() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public int getVehiculeId() {
        return vehiculeId;
    }

    public void setVehiculeId(int vehiculeId) {
        this.vehiculeId = vehiculeId;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public BigDecimal getPrixTotal() {
        return prixTotal;
    }

    public void setPrixTotal(BigDecimal prixTotal) {
        this.prixTotal = prixTotal;
    }

    public StatutLocation getStatut() {
        return statut;
    }

    public void setStatut(StatutLocation statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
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

    public String getImmatriculationVehicule() {
        return immatriculationVehicule;
    }

    public void setImmatriculationVehicule(String immatriculationVehicule) {
        this.immatriculationVehicule = immatriculationVehicule;
    }

    public BigDecimal getMontantPaye() {
        return montantPaye;
    }

    public void setMontantPaye(BigDecimal montantPaye) {
        this.montantPaye = montantPaye == null ? BigDecimal.ZERO : montantPaye;
    }

    /** Nombre de jours facturés = dateFin - dateDebut (0 si les dates sont absentes). */
    public int getNombreJours() {
        if (dateDebut == null || dateFin == null) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    /** Reste à payer (jamais négatif). */
    public BigDecimal getResteAPayer() {
        BigDecimal total = prixTotal == null ? BigDecimal.ZERO : prixTotal;
        BigDecimal reste = total.subtract(montantPaye == null ? BigDecimal.ZERO : montantPaye);
        return reste.signum() < 0 ? BigDecimal.ZERO : reste;
    }

    /** Vrai si la location peut encore être modifiée ou annulée. */
    public boolean isModifiable() {
        return statut != null && statut.estModifiable();
    }

    public String getDateDebutFormatee() {
        return dateDebut == null ? "" : dateDebut.format(FORMAT_DATE);
    }

    public String getDateFinFormatee() {
        return dateFin == null ? "" : dateFin.format(FORMAT_DATE);
    }

    public String getDateCreationFormatee() {
        return dateCreation == null ? "" : dateCreation.format(FORMAT_DATE_HEURE);
    }

    @Override
    public String toString() {
        return "Location{id=" + id + ", vehiculeId=" + vehiculeId + ", clientId=" + clientId
                + ", " + dateDebut + " -> " + dateFin + ", statut=" + statut + "}";
    }
}