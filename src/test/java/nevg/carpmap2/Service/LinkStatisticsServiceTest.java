package nevg.carpmap2.Service;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import static org.junit.jupiter.api.Assertions.*;

class LinkStatisticsServiceTest {
    @Test void upgradesExistingLinksAndPreservesVisitsAcrossRenamesAndDeletion() {
        var jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:linkUpgrade;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", ""));
        jdbc.execute("CREATE TABLE links(id BIGINT AUTO_INCREMENT PRIMARY KEY, url VARCHAR(512), path VARCHAR(512) UNIQUE)");
        jdbc.update("INSERT INTO links(url,path) VALUES ('https://carpmap.bg/reservoirs/a','/reservoirs/a')");
        var service = new LinkStatisticsService(jdbc);
        service.initialize();
        service.initialize();
        var today = service.today();
        service.record("/reservoirs/a");
        service.rename("/reservoirs/a", "/reservoirs/b");
        assertEquals(1, service.report(today, today, "path").getFirst().totalViews());
        service.register("/reservoirs/c");
        service.record("/reservoirs/c");
        service.deactivate("/reservoirs/c");
        service.record("/reservoirs/c");
        service.rename("/reservoirs/b", "/reservoirs/c");
        assertEquals(java.util.List.of(new LinkStatisticsService.Row("/reservoirs/c", 2, 2)),
                service.report(today, today, "path"));
        service.deactivate("/reservoirs/c");
        assertTrue(service.report(today, today, "path").isEmpty());
        service.register("/reservoirs/c");
        assertEquals(2, service.report(today, today, "path").getFirst().totalViews());
    }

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