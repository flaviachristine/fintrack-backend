package portfolio.fintrack.dto.transaction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import portfolio.fintrack.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
    @NotBlank(message = "Descrição deve ser obrigatória")
    @Size(max = 45, message = "Descrição deve ter no máximo 45 caracteres")
    String description,

    @NotNull(message = "Quantidade deve ser obrigatória")
    @Positive(message = "A quantidade deve ser maior que zero")
    BigDecimal amount,

    @NotNull(message = "Tipo deve ser obrigatório")
    TransactionType type,

    @NotNull(message = "Data deve ser obrigatória")
    LocalDate date,

    @NotNull(message = "Categoria deve ser obrigatória")
    Long categoryId
) {
}
