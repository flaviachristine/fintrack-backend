package portfolio.fintrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import portfolio.fintrack.entity.Transaction;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByIdAndUserId(Long id, Long userId);
    boolean existsByCategoryId(Long categoryId);
}
