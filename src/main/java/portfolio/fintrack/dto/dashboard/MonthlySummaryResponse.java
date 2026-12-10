package portfolio.fintrack.dto.dashboard;

import java.math.BigDecimal;

public record MonthlySummaryResponse(
        String month,
        BigDecimal income,
        BigDecimal expense
) {
}
