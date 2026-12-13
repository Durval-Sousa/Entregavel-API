package Api.seguranca.controller;

import Api.seguranca.config.OpenApiConfig;
import Api.seguranca.dto.AlterarPerfilRequest;
import Api.seguranca.dto.AtualizarUsuarioRequest;
import Api.seguranca.dto.ErroResponse;
import Api.seguranca.dto.PaginaResponse;
import Api.seguranca.dto.UsuarioResponse;
import Api.seguranca.security.UsuarioAutenticado;
import Api.seguranca.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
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
@Tag(
        name = "3. Administracao",
        description = "Operacoes administrativas de usuarios"
)
@SecurityRequirement(name = OpenApiConfig.BEARER)
@ApiResponse(responseCode = "401", description = "Token ausente ou invalido")
@ApiResponse(responseCode = "403", description = "Acesso administrativo exigido")
public class UsuarioAdminController {

    private final UsuarioService usuarioService;

    public UsuarioAdminController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios (admin)")
    @ApiResponse(responseCode = "200", description = "Lista sem senhas")
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/pesquisa")
    @Operation(
            summary = "Pesquisar usuarios com filtros e paginacao (admin)",
            description = """
                    Filtros opcionais combinaveis:
                    nome por trecho, email exato e perfil.
                    A primeira pagina e 0. Tamanho entre 1 e 100.
                    """
    )
    @ApiResponse(responseCode = "200", description = "Pagina de usuarios")
    @ApiResponse(responseCode = "400", description = "Parametros invalidos")
    public PaginaResponse<UsuarioResponse> pesquisar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String perfil,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho
    ) {
        return usuarioService.pesquisar(
                nome, email, perfil, pagina, tamanho
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuario por ID (admin)")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Atualizar nome e email (admin)",
            description = "Nao modifica senha nem perfil."
    )
    @ApiResponse(responseCode = "200", description = "Usuario atualizado")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    @ApiResponse(responseCode = "409", description = "Email ja cadastrado")
    public UsuarioResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarUsuarioRequest body
    ) {
        return usuarioService.atualizar(id, body);
    }

    @PatchMapping("/{id}/perfil")
    @Operation(summary = "Alterar perfil de usuario (admin)")
    @ApiResponse(responseCode = "200", description = "Perfil alterado")
    @ApiResponse(responseCode = "400", description = "Perfil invalido")
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    @ApiResponse(
            responseCode = "422",
            description = "Administrador tentando alterar o proprio perfil"
    )
    public UsuarioResponse alterarPerfil(
            @PathVariable Long id,
            @Valid @RequestBody AlterarPerfilRequest body,
            @AuthenticationPrincipal UsuarioAutenticado logado
    ) {
        return usuarioService.alterarPerfil(
                id, body.perfil(), logado.id()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir usuario (admin)")
    @ApiResponse(responseCode = "204", description = "Usuario excluido")
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    @ApiResponse(
            responseCode = "422",
            description = "Administrador tentando excluir a propria conta"
    )
    public void excluir(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado logado
    ) {
        usuarioService.excluir(id, logado.id());
    }
}