package portfolio.fintrack.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import portfolio.fintrack.entity.TransactionType;

public record CategoryRequest(
    @NotBlank(message = "Nome deve ser obrigatorio")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    String name,


    @NotNull(message = "Tipo deve ser obrigatorio")
    TransactionType type,

    String color

) {
}
