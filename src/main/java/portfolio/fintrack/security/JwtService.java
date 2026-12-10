package portfolio.fintrack.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import portfolio.fintrack.exception.ResourceNotFoundException;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service  // registra a classe no Spring, para ela poder ser injetada em outras
public class JwtService {

    private final SecretKey key;      // a chave usada para assinar e conferir os tokens
    private final long expiration;    // quanto tempo o token vale

    // @Value lê do application.properties: jwt.secret=${JWT_SECRET} e jwt.expiration=86400000
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration}") long expiration) {

        // transforma o texto do segredo numa chave criptográfica
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    // Cria o token depois de um login ou cadastro bem-sucedido
    public String generateToken(String email) {
        Date now = new Date();
        return Jwts.builder()
                .subject(email)                                         // de quem é o token
                .issuedAt(now)                                          // quando foi criado
                .expiration(new Date(now.getTime() + expiration))       // quando vence
                .signWith(key)                                          // assina com a chave secreta
                .compact();                                             // gera o texto final "xxxxx.yyyyy.zzzzz"
    }

    // lê o e-mail de dentro do token (usado pelo filter)
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    // confere se o token é desta pessoa e ainda está dentro da validade
    public boolean isTokenValid(String token, String email) {
        try {
            Claims claims = parseClaims(token);
            return claims.getSubject().equals(email)
                    && claims.getExpiration().after(new Date());
        } catch (JwtException | ResourceNotFoundException e) {
            return false;
        }
    }

    // abre o token, confere a assinatura e devolve o conteúdo (os "claims")
    // se alguém alterou o token ou ele venceu, aqui lança exceção
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}