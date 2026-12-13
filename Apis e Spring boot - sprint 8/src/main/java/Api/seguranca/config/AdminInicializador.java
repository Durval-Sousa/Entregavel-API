package Api.seguranca.config;

import Api.seguranca.model.Perfil;
import Api.seguranca.model.Usuario;
import Api.seguranca.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria o primeiro usuario administrador (dados vindos do .env) caso ele ainda nao exista.
 * Sem isso nao haveria como testar as rotas de admin, pois o /register sempre cria perfil "comum".
 */
@Component
public class AdminInicializador implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicializador.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;

    public AdminInicializador(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                              @Value("${app.admin.email:}") String email,
                              @Value("${app.admin.senha:}") String senha) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            log.warn("ADMIN_EMAIL/ADMIN_SENHA nao definidos no .env - nenhum admin inicial foi criado.");
            return;
        }
        if (repository.existsByEmailIgnoreCase(email)) {
            return;
        }
        repository.save(new Usuario("Administrador", email.trim().toLowerCase(),
                passwordEncoder.encode(senha), Perfil.ADMIN));
        log.info("Usuario administrador inicial criado: {}", email);
    }
}
