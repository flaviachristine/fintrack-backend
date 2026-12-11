package portfolio.fintrack.tests;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import portfolio.fintrack.dto.transaction.TransactionRequest;
import portfolio.fintrack.dto.transaction.TransactionResponse;
import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.Transaction;
import portfolio.fintrack.entity.TransactionType;
import portfolio.fintrack.entity.User;
import portfolio.fintrack.exception.BusinessException;
import portfolio.fintrack.repository.CategoryRepository;
import portfolio.fintrack.repository.TransactionRepository;
import portfolio.fintrack.service.auth.AuthenticatedUserService;
import portfolio.fintrack.service.transaction.TransactionService;
import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock private CategoryRepository categoryRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private AuthenticatedUserService authenticatedUserService;

    @InjectMocks private TransactionService transactionService;

    private User user;
    private Category category;
    private TransactionRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        category = new Category();
        category.setId(10L);
        category.setType(TransactionType.EXPENSE);
        category.setName("Alimentação");
        category.setUser(user);

        request = new TransactionRequest(
                "Almoço",
                new BigDecimal("35.90"),
                TransactionType.EXPENSE,
                LocalDate.of(2026, 12, 10),
                10L
        );
    }

    @Test
    void createShouldReturnResponseWhenValid(){
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.create(request);

        assertEquals("Almoço", response.description());
        assertEquals("Alimentação", response.categoryName());

    }

    @Test
    void createShouldThrowWhenTypeDoesNotMatchCategory(){
        category.setType(TransactionType.INCOME);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));

        assertThrows(BusinessException.class, () -> transactionService.create(request));
        verify(transactionRepository, never()).save(any());
    }



}
