package portfolio.fintrack.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import portfolio.fintrack.entity.User;
import portfolio.fintrack.exception.ResourceNotFoundException;
import portfolio.fintrack.repository.UserRepository;

@Service                    // registra no Spring
@RequiredArgsConstructor    // Lombok cria um construtor com os campos "final" → o Spring injeta o repository
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    // O Spring chama de "username", mas no nosso app o login é o e-mail
    @Override
    public UserDetails loadUserByUsername(String email) throws ResourceNotFoundException {

        // Busca no banco; se não achar, lança a exceção que o Spring Security espera
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + email));

        // Converte a SUA entidade User no UserDetails do Spring.
        // Nome completo porque a nossa entidade também se chama User.
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())   // o hash do banco; o Spring compara com BCrypt
                .roles("USER")                      // todo mundo tem o mesmo papel neste app
                .build();
    }
}