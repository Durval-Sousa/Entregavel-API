package Api.seguranca.model;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Perfis de acesso do sistema (RBAC).
 * No banco e no JSON o valor e gravado em minusculas: "comum" ou "admin".
 */
public enum Perfil {
    COMUM("comum"),
    ADMIN("admin");

    private final String valor;

    Perfil(String valor) {
        this.valor = valor;
    }

    @JsonValue
    public String getValor() {
        return valor;
    }

    public static Perfil fromValor(String valor) {
        for (Perfil p : values()) {
            if (p.valor.equalsIgnoreCase(valor) || p.name().equalsIgnoreCase(valor)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Perfil invalido: " + valor);
    }
}
