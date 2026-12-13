package Api.seguranca.security;

import Api.seguranca.dto.ErroResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    /** Rotas publicas: registro, login e documentacao Swagger. */
    private static final String[] ROTAS_PUBLICAS_DOCS = {
            "/api-docs", "/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/v3/api-docs", "/error"
    };

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AdminAuthorizationFilter adminAuthorizationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          AdminAuthorizationFilter adminAuthorizationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.adminAuthorizationFilter = adminAuthorizationFilter;
    }

    /** Hash de senha de mao unica com BCrypt (custo 12). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API REST stateless com JWT: sem sessao e sem CSRF (o token nao e enviado por cookie)
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/register", "/login").permitAll()
                        .requestMatchers(ROTAS_PUBLICAS_DOCS).permitAll()
                        // Defesa em profundidade: alem do AdminAuthorizationFilter, a regra tambem fica aqui
                        .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> escrever(res, 401, "Unauthorized",
                                "Autenticacao necessaria. Envie o header Authorization: Bearer <token>.", req.getRequestURI()))
                        .accessDeniedHandler((req, res, ex) -> escrever(res, 403, "Forbidden",
                                "Acesso negado: voce nao tem permissao para este recurso.", req.getRequestURI()))
                )
                // 1) Middleware de autenticacao (JWT)  2) Middleware de autorizacao (RBAC admin)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(adminAuthorizationFilter, JwtAuthenticationFilter.class);

        return http.build();
    }

    /** Impede que o Spring Boot registre os filtros uma segunda vez fora da cadeia de seguranca. */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> desativarRegistroJwt(JwtAuthenticationFilter f) {
        FilterRegistrationBean<JwtAuthenticationFilter> reg = new FilterRegistrationBean<>(f);
        reg.setEnabled(false);
        return reg;
    }

    @Bean
    public FilterRegistrationBean<AdminAuthorizationFilter> desativarRegistroAdmin(AdminAuthorizationFilter f) {
        FilterRegistrationBean<AdminAuthorizationFilter> reg = new FilterRegistrationBean<>(f);
        reg.setEnabled(false);
        return reg;
    }

    private static void escrever(HttpServletResponse res, int status, String erro, String msg, String caminho)
            throws java.io.IOException {
        res.setStatus(status);
        res.setCharacterEncoding(StandardCharsets.UTF_8.name());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.getWriter().write(ErroResponse.of(status, erro, msg, caminho).toJson());
    }
}
