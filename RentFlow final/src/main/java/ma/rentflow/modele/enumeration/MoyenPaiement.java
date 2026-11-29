package ma.rentflow.modele.enumeration;

/** Moyen de paiement enregistré. Aucune donnée de carte bancaire n'est jamais stockée. */
public enum MoyenPaiement {

    ESPECES("Espèces"),
    VIREMENT("Virement"),
    CARTE_AGENCE("Carte (en agence)");

    private final String libelle;

    MoyenPaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getCode() {
        return name();
    }

    public String getLibelle() {
        return libelle;
    }

    public static MoyenPaiement depuisCode(String code) {
        if (code == null) {
            return null;
        }
        for (MoyenPaiement m : values()) {
            if (m.name().equalsIgnoreCase(code.trim())) {
                return m;
            }
        }
        return null;
    }
}