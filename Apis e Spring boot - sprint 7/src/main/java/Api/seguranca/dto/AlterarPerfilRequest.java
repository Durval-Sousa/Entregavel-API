package Api.seguranca.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Novo perfil do usuario")
public record AlterarPerfilRequest(
        @Schema(example = "admin", allowableValues = {"comum", "admin"})
        @NotBlank(message = "O perfil e obrigatorio")
        @Pattern(regexp = "(?i)comum|admin", message = "Perfil deve ser 'comum' ou 'admin'")
        String perfil
) {
}
