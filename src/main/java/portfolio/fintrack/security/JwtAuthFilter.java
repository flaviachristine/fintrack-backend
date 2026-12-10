package portfolio.fintrack.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import portfolio.fintrack.exception.ResourceNotFoundException;

import java.io.IOException;

@Component                   // registra no Spring para o SecurityConfig poder injetar
@RequiredArgsConstructor // Lombok cria um construtor com os campos "final" → o Spring injeta o repository
public class JwtAuthFilter extends OncePerRequestFilter {   // roda uma única vez por requisição

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;    // o Spring entrega o seu UserDetailsServiceImpl

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Lê o cabeçalho "Authorization"
        String authHeader = request.getHeader("Authorization");

        // 2. Sem token? Deixa passar sem autenticar — o SecurityConfig decide se a rota exige login
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Tira o "Bearer " (7 caracteres) e fica só com o token
        String token = authHeader.substring(7);

        try {
            // 4. Descobre de quem é o token
            String email = jwtService.extractEmail(token);

            // 5. Só autentica se ainda não houver alguém autenticado nesta requisição
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // 6. Token válido → avisa o Spring: "esta requisição é deste usuário"
                if (jwtService.isTokenValid(token, userDetails.getUsername())) {
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (JwtException | ResourceNotFoundException | UsernameNotFoundException e) {
            // Token falso, vencido, malformado ou usuário apagado → segue sem autenticar (vira 401)
        }

        // 7. Continua o caminho da requisição até o controller
        filterChain.doFilter(request, response);
    }
}