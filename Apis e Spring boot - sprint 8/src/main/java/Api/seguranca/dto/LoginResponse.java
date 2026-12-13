package Api.seguranca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta do login com o token JWT")
public record LoginResponse(
        @Schema(description = "Token JWT para enviar no header Authorization: Bearer <token>",
                example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,

        @Schema(example = "Bearer")
        String tipo,

        @Schema(description = "Tempo de validade do token em segundos", example = "3600")
        long expiraEmSegundos,

        UsuarioResponse usuario
) {
}
