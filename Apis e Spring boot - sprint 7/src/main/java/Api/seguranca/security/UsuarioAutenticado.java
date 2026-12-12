package Api.seguranca.security;

import Api.seguranca.model.Perfil;

/** Dados do usuario extraidos do token JWT e guardados no contexto de seguranca. */
public record UsuarioAutenticado(Long id, String email, Perfil perfil) {

    public boolean isAdmin() {
        return perfil == Perfil.ADMIN;
    }
}
