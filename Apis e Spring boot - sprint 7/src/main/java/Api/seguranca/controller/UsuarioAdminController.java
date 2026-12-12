package Api.seguranca.controller;

import Api.seguranca.config.OpenApiConfig;
import Api.seguranca.dto.AlterarPerfilRequest;
import Api.seguranca.dto.ErroResponse;
import Api.seguranca.dto.UsuarioResponse;
import Api.seguranca.security.UsuarioAutenticado;
import Api.seguranca.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "3. Administracao", description = "Rotas administrativas: exigem token JWT de um usuario com perfil 'admin' (senao 403)")
@SecurityRequirement(name = OpenApiConfig.BEARER)
@ApiResponse(responseCode = "401", description = "Token ausente, invalido ou expirado",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
@ApiResponse(responseCode = "403", description = "Usuario logado nao possui o perfil 'admin'",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
public class UsuarioAdminController {

    private final UsuarioService usuarioService;

    public UsuarioAdminController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios (admin)")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios (sem senhas)",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = UsuarioResponse.class))))
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuario por id (admin)")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado",
            content = @Content(schema = @Schema(implementation = UsuarioResponse.class)))
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public UsuarioResponse buscar(@Parameter(description = "ID do usuario", example = "2") @PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PatchMapping("/{id}/perfil")
    @Operation(summary = "Alterar perfil de um usuario (admin)", description = "Promove para 'admin' ou rebaixa para 'comum'.")
    @ApiResponse(responseCode = "200", description = "Perfil alterado",
            content = @Content(schema = @Schema(implementation = UsuarioResponse.class)))
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "422", description = "Admin tentando alterar o proprio perfil",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public UsuarioResponse alterarPerfil(@Parameter(description = "ID do usuario", example = "2") @PathVariable Long id,
                                         @Valid @RequestBody AlterarPerfilRequest body,
                                         @AuthenticationPrincipal UsuarioAutenticado logado) {
        return usuarioService.alterarPerfil(id, body.perfil(), logado.id());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir usuario (admin)", description = "Rota protegida pelo middleware de autorizacao (RBAC).")
    @ApiResponse(responseCode = "204", description = "Usuario excluido")
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "422", description = "Admin tentando excluir a propria conta",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public void excluir(@Parameter(description = "ID do usuario", example = "2") @PathVariable Long id,
                        @AuthenticationPrincipal UsuarioAutenticado logado) {
        usuarioService.excluir(id, logado.id());
    }
}
