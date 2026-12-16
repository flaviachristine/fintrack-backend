package portfolio.fintrack.service.auth;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import portfolio.fintrack.dto.auth.AuthResponse;
import portfolio.fintrack.dto.auth.LoginRequest;
import portfolio.fintrack.dto.auth.RegisterRequest;
import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.TransactionType;
import portfolio.fintrack.entity.User;
import portfolio.fintrack.exception.BusinessException;
import portfolio.fintrack.exception.ResourceNotFoundException;
import portfolio.fintrack.repository.CategoryRepository;
import portfolio.fintrack.repository.UserRepository;
import portfolio.fintrack.security.JwtService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new BusinessException("Email ja cadastrado");
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        categoryRepository.saveAll(List.of(
                createCategory("Alimentação", TransactionType.EXPENSE, "#D42300", savedUser),
                createCategory("Faculdade", TransactionType.EXPENSE, "#682CA3", savedUser),
                createCategory("Salário", TransactionType.INCOME, "#6AC722", savedUser),
                createCategory("Mesada", TransactionType.INCOME, "#D119AE", savedUser)
                ));

        String token = jwtService.generateToken(savedUser.getEmail());

        return new AuthResponse(savedUser.getName(), savedUser.getEmail(), token);
    }

    public AuthResponse login(LoginRequest request){
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(user.getName(), user.getEmail(), token);
    }

    private Category createCategory(String name, TransactionType type, String color, User user) {
        Category category = new Category();   // ficha em branco
        category.setName(name);               // "Alimentação", "Salário"...
        category.setType(type);               // EXPENSE ou INCOME
        category.setColor(color);             // "#EF4444"...
        category.setUser(user);               // o dono da categoria (o savedUser)
        return category;
    }
}
