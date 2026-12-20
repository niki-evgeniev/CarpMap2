package nevg.carpmap2.Controller;

import nevg.carpmap2.Service.LinkStatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;
import java.util.Map;

@Controller
public class LinkStatisticsController {
    private final LinkStatisticsService statistics;

    public LinkStatisticsController(LinkStatisticsService statistics) {
        this.statistics = statistics;
    }

    @GetMapping("/admin/settings/links")
    public String links(@RequestParam(defaultValue = "today") String period,
                        @RequestParam(required = false) LocalDate from,
                        @RequestParam(required = false) LocalDate to,
                        @RequestParam(defaultValue = "period") String sort, Model model) {
        LocalDate today = statistics.today();
        switch (period) {
            case "yesterday" -> { from = today.minusDays(1); to = from; }
            case "dayBefore" -> { from = today.minusDays(2); to = from; }
            case "week" -> { from = today.minusDays(6); to = today; }
            case "month" -> { from = today.minusDays(29); to = today; }
            case "custom" -> {
                if (to == null || to.isAfter(today)) to = today;
                if (from == null || from.isAfter(to)) from = to;
            }
            default -> { period = "today"; from = today; to = today; }
        }
        if (!sort.equals("total") && !sort.equals("path")) sort = "period";
        var rows = statistics.report(from, to, sort);
        model.addAllAttributes(Map.of("period", period, "from", from, "to", to, "today", today,
                "sort", sort, "rows", rows, "periodViews", rows.stream().mapToLong(LinkStatisticsService.Row::periodViews).sum(),
                "totalViews", rows.stream().mapToLong(LinkStatisticsService.Row::totalViews).sum()));
        return "admin-links";
    }
}