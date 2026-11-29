
package ma.rentflow.modele.enumeration;

public enum Role {

    ADMIN("ADMIN"),
    CLIENT("CLIENT");

    private final String code;

    Role(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static Role depuisCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Le rôle ne peut pas être null.");
        }

        for (Role role : values()) {
            if (role.code.equalsIgnoreCase(code.trim())) {
                return role;
            }
        }

        throw new IllegalArgumentException("Rôle inconnu : " + code);
    }
}
