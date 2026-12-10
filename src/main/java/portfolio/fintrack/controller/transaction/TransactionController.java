package portfolio.fintrack.controller.transaction;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import portfolio.fintrack.dto.category.CategoryRequest;
import portfolio.fintrack.dto.category.CategoryResponse;
import portfolio.fintrack.dto.transaction.TransactionRequest;
import portfolio.fintrack.dto.transaction.TransactionResponse;
import portfolio.fintrack.service.transaction.TransactionService;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public List<TransactionResponse> findAll(@RequestParam YearMonth month){
        return transactionService.findAll(month);
    }

    @PostMapping("create-transaction")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody TransactionRequest request){
        return transactionService.create(request);
    }

    @PutMapping("/{id}")
    public TransactionResponse update(@PathVariable Long id, @Valid @RequestBody TransactionRequest request){
        return transactionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        transactionService.delete(id);
    }
}
