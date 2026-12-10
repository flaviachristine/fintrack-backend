package portfolio.fintrack.service.dashboard;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import portfolio.fintrack.dto.dashboard.CategorySummaryResponse;
import portfolio.fintrack.dto.dashboard.MonthlySummaryResponse;
import portfolio.fintrack.dto.dashboard.SummaryResponse;
import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.Transaction;
import portfolio.fintrack.entity.TransactionType;
import portfolio.fintrack.entity.User;
import portfolio.fintrack.repository.TransactionRepository;
import portfolio.fintrack.service.auth.AuthenticatedUserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SummaryService {
    private final TransactionRepository transactionRepository;
    private final AuthenticatedUserService authenticatedUserService;

    @Transactional(readOnly = true)
    public SummaryResponse getSummary(YearMonth month){
        User user = authenticatedUserService.getCurrentUser();

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        List<Transaction> transactionsList = transactionRepository.findAllByUserIdAndDateBetweenOrderByDateDesc(user.getId(), start, end);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;


        for (int i = 0; i < transactionsList.size(); i++) {
            if(transactionsList.get(i).getType().equals(TransactionType.INCOME)){
                totalIncome = totalIncome.add(transactionsList.get(i).getAmount());
            }else {
                totalExpense = totalExpense.add(transactionsList.get(i).getAmount());
            }
        }

        BigDecimal balance = totalIncome.subtract(totalExpense);
        return new SummaryResponse(totalIncome, totalExpense, balance);
    }

    private List<Transaction> findMonthTransactions(YearMonth month){
        User user = authenticatedUserService.getCurrentUser();

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        return transactionRepository.findAllByUserIdAndDateBetweenOrderByDateDesc(user.getId(), start, end);
    }
    @Transactional(readOnly = true)
    public List<CategorySummaryResponse> getByCategory(YearMonth month){

        User user = authenticatedUserService.getCurrentUser();

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        List<Transaction> transactionList = transactionRepository.findAllByUserIdAndDateBetweenOrderByDateDesc(user.getId(), start, end);

        // total vazio para cada categoria
        Map<Category, BigDecimal> totals = new LinkedHashMap<>();

        for (int i = 0; i < transactionList.size(); i++) {
            //se for entrada seguir
            if(transactionList.get(i).getType().equals(TransactionType.INCOME)){
                continue;
            }
            //pega a categoria do indice atual
            Category category = transactionList.get(i).getCategory();

            //quanto a categoria tem agora e se nao ter o default é zero
            BigDecimal currentTotal = totals.getOrDefault(category, BigDecimal.ZERO);

            //soma o valor da transacao e guarda no total
            totals.put(category, currentTotal.add(transactionList.get(i).getAmount()));
        }

        //transforma a agenda em uma lista de responses
        List<CategorySummaryResponse> result = new ArrayList<>();

        for (Map.Entry<Category, BigDecimal> entry : totals.entrySet()){
            Category category = entry.getKey(); //categoria
            BigDecimal total = entry.getValue(); //gasto

            result.add(new CategorySummaryResponse(category.getName(), category.getColor(), total));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<MonthlySummaryResponse> getMonthly(int year){

        List<MonthlySummaryResponse> result = new ArrayList<>();

        for (int i = 1; i <= 12; i++) {
            YearMonth yearMonth = YearMonth.of(year, i);
            SummaryResponse summaryResponse = getSummary(yearMonth);

            result.add(new MonthlySummaryResponse(
                    yearMonth.toString(),
                    summaryResponse.totalIncome(),
                    summaryResponse.totalExpense()
            ));
        }
        return result;
    }

}
