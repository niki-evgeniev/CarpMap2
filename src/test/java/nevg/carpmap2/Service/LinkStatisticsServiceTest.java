package nevg.carpmap2.Service;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import static org.junit.jupiter.api.Assertions.*;

class LinkStatisticsServiceTest {
    @Test void recordsOnlyKnownLinksAndReportsDailyHistory() {
        var jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:linkStatsTests;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", ""));
        var service = new LinkStatisticsService(jdbc);
        var source = new org.springframework.jdbc.datasource.init.ResourceDatabasePopulator(new org.springframework.core.io.ClassPathResource("link-statistics-schema.sql"));
        source.execute(jdbc.getDataSource());
        jdbc.update("INSERT INTO links(url,path) VALUES (?,?)", "https://carpmap.bg/info", "/info");
        jdbc.update("INSERT INTO links(url,path) VALUES (?,?)", "https://carpmap.bg/about", "/about");
        service.record("/info"); service.record("/info/"); service.record("/unknown");
        var today = service.today();
        var rows = service.report(today, today, "period");
        assertEquals(2, rows.size()); assertEquals("/info", rows.getFirst().path()); assertEquals(2, rows.getFirst().periodViews());
        assertEquals(0, service.report(today.minusDays(1), today.minusDays(1), "period").getFirst().periodViews());
        assertEquals("/about", service.report(today, today, "path").getFirst().path());
    }
}