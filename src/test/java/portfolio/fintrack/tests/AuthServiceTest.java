package portfolio.fintrack.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import portfolio.fintrack.dto.auth.AuthResponse;
import portfolio.fintrack.dto.auth.RegisterRequest;
import portfolio.fintrack.dto.transaction.TransactionRequest;
import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.TransactionType;
import portfolio.fintrack.entity.User;
import portfolio.fintrack.exception.BusinessException;
import portfolio.fintrack.repository.CategoryRepository;
import portfolio.fintrack.repository.TransactionRepository;
import portfolio.fintrack.repository.UserRepository;
import portfolio.fintrack.security.JwtService;
import portfolio.fintrack.service.auth.AuthService;
import portfolio.fintrack.service.auth.AuthenticatedUserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;

    @InjectMocks private AuthService authService;

    private User user;
    private Category category;
    private RegisterRequest registerRequest;

    @Captor
    private ArgumentCaptor<List<Category>> categoriesCaptor;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(
                "flávia",
                "flavia@email.com",
                "123456"
        );
    }

    @Test
    void registerShouldThrowWhenEmailExists(){
        when(userRepository.existsByEmail(registerRequest.email())).thenReturn(true);

        assertThrows(BusinessException.class, () -> authService.register(registerRequest));

        verify(userRepository, never()).save(any());
    }

    @Test
    void registerShouldCreateDefaultCategories(){
        when(userRepository.existsByEmail(registerRequest.email())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.password())).thenReturn("senha-crip");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(registerRequest.email())).thenReturn("token-fake");

        AuthResponse response = authService.register(registerRequest);

        assertEquals("token-fake", response.token());

        verify(categoryRepository).saveAll(categoriesCaptor.capture());
        assertEquals(4, categoriesCaptor.getValue().size());
    }
}
