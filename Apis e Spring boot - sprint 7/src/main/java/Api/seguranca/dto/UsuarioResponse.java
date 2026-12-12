package Api.seguranca.dto;

import Api.seguranca.model.Perfil;
import Api.seguranca.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Representacao publica do usuario.
 * IMPORTANTE: nao possui o campo "senha" - a API nunca devolve a senha, nem o hash.
 */
@Schema(description = "Dados publicos do usuario (sem a senha)")
public record UsuarioResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Maria Silva") String nome,
        @Schema(example = "maria@exemplo.com") String email,
        @Schema(example = "comum", allowableValues = {"comum", "admin"}) Perfil perfil,
        LocalDateTime criadoEm
) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(), u.getCriadoEm());
    }
}
