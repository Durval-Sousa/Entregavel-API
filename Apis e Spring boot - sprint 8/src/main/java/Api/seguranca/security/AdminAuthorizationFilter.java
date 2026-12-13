package Api.seguranca.security;

import Api.seguranca.dto.ErroResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * MIDDLEWARE DE AUTORIZACAO - RBAC (Parte 3).
 *
 * Executa DEPOIS do JwtAuthenticationFilter. Para as rotas administrativas
 * (/usuarios e /usuarios/**, ex.: DELETE /usuarios/{id}), verifica o perfil do usuario logado:
 *  - sem token valido  -> 401 Unauthorized
 *  - perfil != "admin" -> 403 Forbidden
 *  - perfil  = "admin" -> libera o acesso
 */
@Component
public class AdminAuthorizationFilter extends OncePerRequestFilter {

    /** Rotas que exigem o perfil "admin". */
    public static final List<String> ROTAS_ADMIN = List.of("/usuarios", "/usuarios/**");

    private final AntPathMatcher matcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String caminho = request.getRequestURI().substring(request.getContextPath().length());
        return ROTAS_ADMIN.stream().noneMatch(p -> matcher.match(p, caminho));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof UsuarioAutenticado usuario)) {
            responder(request, response, 401, "Unauthorized",
                    "Autenticacao necessaria. Envie o header Authorization: Bearer <token>.");
            return;
        }

        if (!usuario.isAdmin()) {
            responder(request, response, 403, "Forbidden",
                    "Acesso negado: esta rota exige o perfil 'admin'.");
            return;
        }

        chain.doFilter(request, response);
    }

    private void responder(HttpServletRequest request, HttpServletResponse response,
                           int status, String erro, String mensagem) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(ErroResponse.of(status, erro, mensagem, request.getRequestURI()).toJson());
    }
}
