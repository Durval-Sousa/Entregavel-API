package Api.seguranca.security;

import Api.seguranca.model.Perfil;

public record UsuarioAutenticado(
        Long id,
        String email,
        Perfil perfil
) {

    public boolean isAdmin() {
        return perfil == Perfil.ADMIN;
    }
}