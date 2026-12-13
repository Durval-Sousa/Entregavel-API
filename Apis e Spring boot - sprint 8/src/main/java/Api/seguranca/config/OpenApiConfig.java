package Api.seguranca.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuracao do Swagger/OpenAPI.
 * Define o esquema de seguranca "bearerAuth" (HTTP Bearer / JWT), que faz aparecer
 * o botao "Authorize" no Swagger UI para colar o token e testar as rotas protegidas.
 */
@Configuration
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI apiSegurancaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Seguranca - Autenticacao, JWT e RBAC")
                        .version("1.0.0")
                        .description("""
                                API protegida com cadastro de usuarios, senhas com hash BCrypt, \
                                login com JWT e controle de acesso por perfil (comum / admin).

                                Como testar: 1) faca POST /login; 2) copie o campo "token"; \
                                3) clique em Authorize e cole o token; 4) chame as rotas protegidas.""")
                        .contact(new Contact().name("Durval Sousa")))
                .servers(List.of(new Server().url("http://localhost:8080").description("Desenvolvimento local")))
                .components(new Components()
                        .addSecuritySchemes(BEARER, new SecurityScheme()
                                .name(BEARER)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Cole apenas o token JWT retornado pelo POST /login (sem a palavra Bearer)")));
    }
}
