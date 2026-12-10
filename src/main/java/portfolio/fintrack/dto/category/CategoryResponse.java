package portfolio.fintrack.dto.category;

import portfolio.fintrack.entity.TransactionType;

public record CategoryResponse(
    Long id,
    String name,
    TransactionType type,
    String color
) {
}
