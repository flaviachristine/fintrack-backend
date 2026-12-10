package portfolio.fintrack.controller.dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import portfolio.fintrack.dto.dashboard.CategorySummaryResponse;
import portfolio.fintrack.dto.dashboard.MonthlySummaryResponse;
import portfolio.fintrack.dto.dashboard.SummaryResponse;
import portfolio.fintrack.service.dashboard.SummaryService;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class SummaryController {
    private final SummaryService service;

    @GetMapping
    public SummaryResponse findAll(@RequestParam YearMonth month){
        return service.getSummary(month);
    }

    @GetMapping("/by-category")
    public List<CategorySummaryResponse> getByCategory(@RequestParam YearMonth month){
        return service.getByCategory(month);
    }

    @GetMapping("/monthly")
    public List<MonthlySummaryResponse> getMonthly(@RequestParam int year){
        return service.getMonthly(year);
    }
}
