package ma.rentflow.modele.enumeration;

/** Statut d'un paiement (simple enregistrement comptable). */
public enum StatutPaiement {

    EN_ATTENTE("En attente"),
    VALIDE("Validé"),
    REFUSE("Refusé"),
    REMBOURSE("Remboursé");

    private final String libelle;

    StatutPaiement(String libelle) {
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

    /** Seuls les paiements validés comptent dans les revenus. */
    public boolean compteDansRevenus() {
        return this == VALIDE;
    }

    public static StatutPaiement depuisCode(String code) {
        if (code == null) {
            return null;
        }
        for (StatutPaiement s : values()) {
            if (s.name().equalsIgnoreCase(code.trim())) {
                return s;
            }
        }
        return null;
    }
}