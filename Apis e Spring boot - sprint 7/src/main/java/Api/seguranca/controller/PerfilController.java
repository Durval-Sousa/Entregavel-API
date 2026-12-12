package Api.seguranca.controller;

import Api.seguranca.config.OpenApiConfig;
import Api.seguranca.dto.ErroResponse;
import Api.seguranca.dto.UsuarioResponse;
import Api.seguranca.security.UsuarioAutenticado;
import Api.seguranca.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "2. Perfil", description = "Rota privada: exige token JWT valido")
@SecurityRequirement(name = OpenApiConfig.BEARER)
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/perfil")
    @Operation(summary = "Dados do usuario logado (privada)",
            description = "Retorna os dados do dono do token. Qualquer perfil (comum ou admin) pode acessar.")
    @ApiResponse(responseCode = "200", description = "Dados do usuario",
            content = @Content(schema = @Schema(implementation = UsuarioResponse.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente, invalido ou expirado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public UsuarioResponse perfil(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return usuarioService.buscarPorId(usuario.id());
    }
}
