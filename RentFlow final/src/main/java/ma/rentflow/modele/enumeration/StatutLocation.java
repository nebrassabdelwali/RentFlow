package ma.rentflow.modele.enumeration;

/** Statut d'une location. */
public enum StatutLocation {

    EN_ATTENTE("En attente"),
    CONFIRMEE("Confirmée"),
    TERMINEE("Terminée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutLocation(String libelle) {
        this.libelle = libelle;
    }

    public String getCode() {
        return name();
    }

    public String getLibelle() {
        return libelle;
    }

    /** Classe CSS du badge, ex. "en-attente". */
    public String getCssClass() {
        return name().toLowerCase().replace('_', '-');
    }

    /**
     * Une location bloque le véhicule sur sa période dès qu'elle n'est pas annulée
     * (règle anti-chevauchement).
     */
    public boolean bloqueLeVehicule() {
        return this != ANNULEE;
    }

    /** Une location peut être modifiée ou annulée tant qu'elle est en attente ou confirmée. */
    public boolean estModifiable() {
        return this == EN_ATTENTE || this == CONFIRMEE;
    }

    public static StatutLocation depuisCode(String code) {
        if (code == null) {
            return null;
        }
        for (StatutLocation s : values()) {
            if (s.name().equalsIgnoreCase(code.trim())) {
                return s;
            }
        }
        return null;
    }
}