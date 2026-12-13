package Api.seguranca.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Atualizacao dos dados cadastrais do usuario")
public record AtualizarUsuarioRequest(

        @NotBlank(message = "O nome e obrigatorio")
        @Size(max = 100, message = "O nome deve ter no maximo 100 caracteres")
        @Schema(example = "Maria Silva")
        String nome,

        @NotBlank(message = "O email e obrigatorio")
        @Email(message = "O email deve ser valido")
        @Size(max = 150, message = "O email deve ter no maximo 150 caracteres")
        @Schema(example = "maria@exemplo.com")
        String email
) {
}