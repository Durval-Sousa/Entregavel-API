package Api.seguranca.security;

import Api.seguranca.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Gera e valida tokens JWT assinados com HMAC-SHA256.
 * Payload: sub = id do usuario, "perfil" = perfil do usuario, "email", iat e exp.
 */
@Service
public class JwtService {

    public static final String CLAIM_PERFIL = "perfil";
    public static final String CLAIM_EMAIL = "email";

    private final SecretKey chave;
    private final Duration validade;

    public JwtService(@Value("${jwt.secret}") String segredo,
                      @Value("${jwt.expiration-minutes:60}") long minutos) {
        if (segredo == null || segredo.isBlank() || segredo.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET ausente ou muito curto. Defina no arquivo .env um segredo com pelo menos 32 caracteres.");
        }
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.validade = Duration.ofMinutes(minutos);
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim(CLAIM_PERFIL, usuario.getPerfil().getValor())
                .claim(CLAIM_EMAIL, usuario.getEmail())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plus(validade)))
                .signWith(chave)
                .compact();
    }

    /**
     * Valida assinatura e expiracao. Lanca JwtException se o token for invalido ou estiver expirado.
     */
    public Claims validar(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getValidadeEmSegundos() {
        return validade.toSeconds();
    }
}
