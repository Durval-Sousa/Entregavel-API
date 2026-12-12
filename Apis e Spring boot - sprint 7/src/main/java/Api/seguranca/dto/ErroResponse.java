package Api.seguranca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Formato padrao de erro da API")
public record ErroResponse(
        @Schema(example = "403") int status,
        @Schema(example = "Forbidden") String erro,
        @Schema(example = "Acesso negado: esta rota exige o perfil 'admin'") String mensagem,
        @Schema(example = "/usuarios/2") String caminho,
        @Schema(description = "Detalhes de validacao (quando houver)") List<String> detalhes,
        Instant timestamp
) {
    public static ErroResponse of(int status, String erro, String mensagem, String caminho) {
        return new ErroResponse(status, erro, mensagem, caminho, List.of(), Instant.now());
    }

    public static ErroResponse of(int status, String erro, String mensagem, String caminho, List<String> detalhes) {
        return new ErroResponse(status, erro, mensagem, caminho, detalhes, Instant.now());
    }

    /** JSON escrito "na mao" pelos filtros de seguranca (que rodam antes do Spring MVC). */
    public String toJson() {
        return "{\"status\":" + status
                + ",\"erro\":\"" + esc(erro) + "\""
                + ",\"mensagem\":\"" + esc(mensagem) + "\""
                + ",\"caminho\":\"" + esc(caminho) + "\""
                + ",\"detalhes\":[]"
                + ",\"timestamp\":\"" + timestamp + "\"}";
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
