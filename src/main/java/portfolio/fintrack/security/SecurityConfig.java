package portfolio.fintrack.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration          // classe de configuração: os métodos com @Bean criam objetos que o Spring gerencia
@EnableWebSecurity      // liga a configuração de segurança personalizada
@RequiredArgsConstructor // Lombok cria um construtor com os campos "final" → o Spring injeta o repository
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;   // o filtro que você cria em seguida

    // As regras de segurança da API
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF protege formulários com sessão/cookie; com JWT no cabeçalho não é necessário
                .csrf(csrf -> csrf.disable())

                // Stateless: o servidor não guarda sessão, cada requisição se identifica pelo token
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Quem pode acessar o quê
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()                                        // cadastro e login: livre
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/auth/**", "/error").permitAll()
                        .anyRequest().authenticated()                                                       // todo o resto: precisa de token
                )

                // Sem token (ou token inválido) → responde 401 em vez do 403 padrão
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))


                // Coloca o nosso filtro JWT antes do filtro de login padrão do Spring
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Criptografa e confere senhas com BCrypt (usado no cadastro e no login)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // O "conferidor de login": usa o seu UserDetailsServiceImpl + o PasswordEncoder acima automaticamente
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}