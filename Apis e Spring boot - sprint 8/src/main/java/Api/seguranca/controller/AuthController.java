package Api.seguranca.controller;

import Api.seguranca.dto.ErroResponse;
import Api.seguranca.dto.LoginRequest;
import Api.seguranca.dto.LoginResponse;
import Api.seguranca.dto.RegisterRequest;
import Api.seguranca.dto.UsuarioResponse;
import Api.seguranca.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "1. Autenticacao", description = "Rotas publicas de cadastro e login")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar novo usuario (publica)",
            description = "Cria um usuario com perfil 'comum'. A senha e salva com hash BCrypt e nunca e devolvida.")
    @ApiResponse(responseCode = "201", description = "Usuario criado",
            content = @Content(schema = @Schema(implementation = UsuarioResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados invalidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "409", description = "E-mail ja cadastrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public UsuarioResponse registrar(@Valid @RequestBody RegisterRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Login (publica)",
            description = "Valida e-mail e senha (compara com o hash do banco) e devolve um token JWT com o id e o perfil do usuario.")
    @ApiResponse(responseCode = "200", description = "Login realizado",
            content = @Content(schema = @Schema(implementation = LoginResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados invalidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "401", description = "E-mail ou senha invalidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
