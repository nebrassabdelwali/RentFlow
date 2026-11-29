package ma.rentflow.modele.enumeration;

/**
 * Statut administratif d'un véhicule.
 * La disponibilité sur une période se calcule avec les locations, pas avec ce statut.
 */
public enum StatutVehicule {

    DISPONIBLE("Disponible"),
    EN_MAINTENANCE("En maintenance"),
    HORS_SERVICE("Hors service");

    private final String libelle;

    StatutVehicule(String libelle) {
        this.libelle = libelle;
    }

    public String getCode() {
        return name();
    }

    public String getLibelle() {
        return libelle;
    }

    /** Classe CSS du badge, ex. "en-maintenance". */
    public String getCssClass() {
        return name().toLowerCase().replace('_', '-');
    }

    /** Un véhicule ne peut être loué que s'il est DISPONIBLE. */
    public boolean estLouable() {
        return this == DISPONIBLE;
    }

    public static StatutVehicule depuisCode(String code) {
        if (code == null) {
            return null;
        }
        for (StatutVehicule s : values()) {
            if (s.name().equalsIgnoreCase(code.trim())) {
                return s;
            }
        }
        return null;
    }
}