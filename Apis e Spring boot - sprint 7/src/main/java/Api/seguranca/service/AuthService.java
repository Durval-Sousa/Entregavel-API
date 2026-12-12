package Api.seguranca.service;

import Api.seguranca.dto.LoginRequest;
import Api.seguranca.dto.LoginResponse;
import Api.seguranca.dto.RegisterRequest;
import Api.seguranca.dto.UsuarioResponse;
import Api.seguranca.exception.CredenciaisInvalidasException;
import Api.seguranca.exception.EmailJaCadastradoException;
import Api.seguranca.model.Perfil;
import Api.seguranca.model.Usuario;
import Api.seguranca.repository.UsuarioRepository;
import Api.seguranca.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Parte 1 - Registro publico.
     * A senha passa por hash BCrypt ANTES de ser salva. Todo novo usuario recebe o perfil "comum"
     * (ninguem consegue se cadastrar como admin pela rota publica).
     */
    @Transactional
    public UsuarioResponse registrar(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new EmailJaCadastradoException(email);
        }
        String hash = passwordEncoder.encode(req.senha());
        Usuario usuario = new Usuario(req.nome().trim(), email, hash, Perfil.COMUM);
        return UsuarioResponse.de(repository.save(usuario));
    }

    /**
     * Parte 2 - Login.
     * Compara a senha enviada com o hash do banco (passwordEncoder.matches) e gera o JWT.
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Usuario usuario = repository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(CredenciaisInvalidasException::new);

        if (!passwordEncoder.matches(req.senha(), usuario.getSenha())) {
            throw new CredenciaisInvalidasException();
        }

        String token = jwtService.gerarToken(usuario);
        return new LoginResponse(token, "Bearer", jwtService.getValidadeEmSegundos(), UsuarioResponse.de(usuario));
    }
}
