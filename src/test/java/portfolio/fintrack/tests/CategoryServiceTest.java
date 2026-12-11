package portfolio.fintrack.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.User;
import portfolio.fintrack.exception.BusinessException;
import portfolio.fintrack.repository.CategoryRepository;
import portfolio.fintrack.repository.TransactionRepository;
import portfolio.fintrack.service.auth.AuthenticatedUserService;
import portfolio.fintrack.service.category.CategoryService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)   // liga o Mockito neste teste
class CategoryServiceTest {

    // @Mock = "dublê": finge ser o repository, responde o que a gente mandar
    @Mock private CategoryRepository categoryRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private AuthenticatedUserService authenticatedUserService;

    // @InjectMocks = cria o service DE VERDADE, injetando os dublês acima nele
    @InjectMocks private CategoryService categoryService;

    private User user;
    private Category category;

    // @BeforeEach = roda antes de CADA teste, preparando dados novos
    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        category = new Category();
        category.setId(10L);
        category.setName("Alimentação");
        category.setUser(user);
    }

    @Test   // teste
    void deleteShouldThrowWhenCategoryHasTransactions() {

        // GIVEN
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(transactionRepository.existsByCategoryId(10L)).thenReturn(true);   // tem transações

        // WHEN + THEN
        assertThrows(BusinessException.class, () -> categoryService.delete(10L));

        // verifica que o delete nunca foi chamado
        verify(categoryRepository, never()).delete(any());
    }

    @Test   // teste
    void deleteShouldDeleteWhenCategoryHasNoTransactions() {

        // GIVEN
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(transactionRepository.existsByCategoryId(10L)).thenReturn(false);   // não tem transações

        // WHEN + THEN
        categoryService.delete(10L);

        verify(categoryRepository, times(1)).delete(category);
    }
}