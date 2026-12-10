package portfolio.fintrack.dto.dashboard;

import java.math.BigDecimal;

public record CategorySummaryResponse(
        String categoryName,
        String color,
        BigDecimal total
) {
}
