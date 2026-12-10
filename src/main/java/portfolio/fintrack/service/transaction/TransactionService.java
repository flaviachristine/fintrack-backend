package portfolio.fintrack.service.transaction;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import portfolio.fintrack.dto.category.CategoryResponse;
import portfolio.fintrack.dto.transaction.TransactionRequest;
import portfolio.fintrack.dto.transaction.TransactionResponse;
import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.Transaction;
import portfolio.fintrack.entity.TransactionType;
import portfolio.fintrack.entity.User;
import portfolio.fintrack.exception.BusinessException;
import portfolio.fintrack.exception.ResourceNotFoundException;
import portfolio.fintrack.repository.CategoryRepository;
import portfolio.fintrack.repository.TransactionRepository;
import portfolio.fintrack.service.auth.AuthenticatedUserService;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final AuthenticatedUserService authenticatedUserService;

    private TransactionResponse toResponse(Transaction transaction){
        return new TransactionResponse(transaction.getId(), transaction.getDescription(), transaction.getAmount(), transaction.getType(), transaction.getDate(), transaction.getCategory().getId(),transaction.getCategory().getName());
    }

    private Transaction findOwnedTransaction(Long id){
        User user = authenticatedUserService.getCurrentUser();

        return transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada: " + user));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll(YearMonth month){
        User user = authenticatedUserService.getCurrentUser();

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        return transactionRepository.findAllByUserIdAndDateBetweenOrderByDateDesc(user.getId(), start, end).stream().map(transaction -> toResponse(transaction)).toList();
    }

    private Category findValidCategory(Long categoryId, TransactionType type){
        User user = authenticatedUserService.getCurrentUser();

        Category category = categoryRepository.findByIdAndUserId(categoryId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria nao encontrada"));

        if(category.getType() != type){
            throw new BusinessException("Tipo de transação nao corresponde ao tipo da categoria");
        }
        return category;
    }

    public TransactionResponse create(TransactionRequest request){
        User user = authenticatedUserService.getCurrentUser();

        Category category = findValidCategory(request.categoryId(), request.type());

        Transaction transaction = new Transaction();
        transaction.setDescription(request.description());
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setDate(request.date());
        transaction.setCategory(category);
        transaction.setUser(user);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return toResponse(savedTransaction);
    }

    public TransactionResponse update(Long id, TransactionRequest request){
        Transaction transaction = findOwnedTransaction(id);

        Category category = findValidCategory(request.categoryId(), request.type());

        transaction.setDescription(request.description());
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setDate(request.date());
        transaction.setCategory(category);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return toResponse(savedTransaction);
    }

    public void delete(Long id){
        Transaction transaction = findOwnedTransaction(id);

        transactionRepository.delete(transaction);
    }

}
