package Api.seguranca.security;

import Api.seguranca.dto.ErroResponse;
import Api.seguranca.model.Perfil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * MIDDLEWARE DE AUTENTICACAO (Parte 2).
 *
 * Intercepta todas as requisicoes, le o header "Authorization: Bearer <token>",
 * verifica se o token JWT e valido (assinatura) e se nao expirou.
 * Se for valido, registra o usuario no contexto de seguranca e libera o acesso.
 * Se o token for invalido/expirado, responde 401 Unauthorized.
 * Se nao houver token, segue a cadeia: rotas privadas serao barradas com 401 pelo SecurityConfig.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIXO = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header == null || !header.startsWith(PREFIXO)) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(PREFIXO.length()).trim();

        try {
            Claims claims = jwtService.validar(token);

            Long id = Long.valueOf(claims.getSubject());
            Perfil perfil = Perfil.fromValor(claims.get(JwtService.CLAIM_PERFIL, String.class));
            String email = claims.get(JwtService.CLAIM_EMAIL, String.class);

            UsuarioAutenticado principal = new UsuarioAutenticado(id, email, perfil);
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
            var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(auth);
            chain.doFilter(request, response);

        } catch (ExpiredJwtException e) {
            responder401(request, response, "Token expirado. Faca login novamente.");
        } catch (JwtException | IllegalArgumentException e) {
            responder401(request, response, "Token invalido.");
        }
    }

    private void responder401(HttpServletRequest request, HttpServletResponse response, String mensagem) throws IOException {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
                ErroResponse.of(401, "Unauthorized", mensagem, request.getRequestURI()).toJson());
    }
}
