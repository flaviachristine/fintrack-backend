package portfolio.fintrack.dto.transaction;

import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
    Long id,
    String description,
    BigDecimal amount,
    TransactionType type,
    LocalDate date,
    Long categoryId,
    String categoryName
) {
}
