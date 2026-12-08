package portfolio.fintrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.Transaction;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByUserId(Long userId);
    Optional<Category> findByIdAndUserId(Long id, Long userId);
}
