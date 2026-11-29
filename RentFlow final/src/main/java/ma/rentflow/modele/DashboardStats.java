package ma.rentflow.modele;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Indicateurs d'un tableau de bord (administrateur ou client).
 * Pour un client : seuls nombreLocations, locationsEnAttente, locationsConfirmees,
 * revenus (total payé) et locationsRecentes sont renseignés.
 */
public class DashboardStats implements Serializable {

    private static final long serialVersionUID = 1L;

    private int nombreVehicules;
    private int vehiculesDisponibles;
    private int nombreClients;
    private int nombreLocations;
    private int locationsEnAttente;
    private int locationsConfirmees;
    private BigDecimal revenus = BigDecimal.ZERO;
    private int nouvellesLocationsAujourdhui;
    private int departsAujourdhui;
    private int retoursAujourdhui;
    private int nombrePaiementsAujourdhui;
    private BigDecimal revenusAujourdhui = BigDecimal.ZERO;
    private BigDecimal revenusMois = BigDecimal.ZERO;
    private int vehiculesEnMaintenance;
    private int nouveauxClientsAujourdhui;
    private List<Location> locationsRecentes = new ArrayList<>();
    private List<Map<String, Object>> revenusMensuels = new ArrayList<>();

    public DashboardStats() {
    }

    public int getNombreVehicules() {
        return nombreVehicules;
    }

    public void setNombreVehicules(int nombreVehicules) {
        this.nombreVehicules = nombreVehicules;
    }

    public int getVehiculesDisponibles() {
        return vehiculesDisponibles;
    }

    public void setVehiculesDisponibles(int vehiculesDisponibles) {
        this.vehiculesDisponibles = vehiculesDisponibles;
    }

    public int getNombreClients() {
        return nombreClients;
    }

    public void setNombreClients(int nombreClients) {
        this.nombreClients = nombreClients;
    }

    public int getNombreLocations() {
        return nombreLocations;
    }

    public void setNombreLocations(int nombreLocations) {
        this.nombreLocations = nombreLocations;
    }

    public int getLocationsEnAttente() {
        return locationsEnAttente;
    }

    public void setLocationsEnAttente(int locationsEnAttente) {
        this.locationsEnAttente = locationsEnAttente;
    }

    public int getLocationsConfirmees() {
        return locationsConfirmees;
    }

    public void setLocationsConfirmees(int locationsConfirmees) {
        this.locationsConfirmees = locationsConfirmees;
    }

    public BigDecimal getRevenus() {
        return revenus;
    }

    public void setRevenus(BigDecimal revenus) {
        this.revenus = revenus == null ? BigDecimal.ZERO : revenus;
    }

    public int getNouvellesLocationsAujourdhui() { return nouvellesLocationsAujourdhui; }
    public void setNouvellesLocationsAujourdhui(int value) { this.nouvellesLocationsAujourdhui = value; }
    public int getDepartsAujourdhui() { return departsAujourdhui; }
    public void setDepartsAujourdhui(int value) { this.departsAujourdhui = value; }
    public int getRetoursAujourdhui() { return retoursAujourdhui; }
    public void setRetoursAujourdhui(int value) { this.retoursAujourdhui = value; }
    public int getNombrePaiementsAujourdhui() { return nombrePaiementsAujourdhui; }
    public void setNombrePaiementsAujourdhui(int value) { this.nombrePaiementsAujourdhui = value; }
    public BigDecimal getRevenusAujourdhui() { return revenusAujourdhui; }
    public void setRevenusAujourdhui(BigDecimal value) { this.revenusAujourdhui = value == null ? BigDecimal.ZERO : value; }

    public BigDecimal getRevenusMois() { return revenusMois; }
    public void setRevenusMois(BigDecimal value) { this.revenusMois = value == null ? BigDecimal.ZERO : value; }
    public int getVehiculesEnMaintenance() { return vehiculesEnMaintenance; }
    public void setVehiculesEnMaintenance(int value) { this.vehiculesEnMaintenance = value; }
    public int getNouveauxClientsAujourdhui() { return nouveauxClientsAujourdhui; }
    public void setNouveauxClientsAujourdhui(int value) { this.nouveauxClientsAujourdhui = value; }

    public List<Map<String, Object>> getRevenusMensuels() { return revenusMensuels; }
    public void setRevenusMensuels(List<Map<String, Object>> values) { this.revenusMensuels = values == null ? new ArrayList<>() : values; }

    public List<Location> getLocationsRecentes() {
        return locationsRecentes;
    }

    public void setLocationsRecentes(List<Location> locationsRecentes) {
        this.locationsRecentes = locationsRecentes == null ? new ArrayList<>() : locationsRecentes;
    }
}