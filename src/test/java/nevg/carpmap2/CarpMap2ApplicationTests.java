package nevg.carpmap2;

import nevg.carpmap2.Service.*;
import nevg.carpmap2.Scheduler.SitemapScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.transaction.annotation.Transactional;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:carpmap2StartupTest;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "carpmap2.database-initialization=false", "carpmap2.scheduling=false"
})
class CarpMap2ApplicationTests {
    @Autowired JdbcTemplate jdbc;
    @Autowired SeoService seo;
    @Autowired SiteNoticeService notice;
    @Autowired SitemapScheduler scheduler;
    @Autowired LlmsService llms;
    @Autowired PublicPageCatalog catalog;
    @Autowired LinkStatisticsService statistics;

    @Test
    @Transactional
    void backfillsExistingPagesAndWritesTheSameLinksToSitemap(@TempDir Path folder) throws Exception {
        jdbc.update("INSERT INTO reservoirs(city, name, url_name) VALUES ('Test', 'Lake', 'test-lake')");
        jdbc.update("INSERT INTO fish_list(name, url_name, added_on_date, count_visitors) VALUES ('Fish','test-fish',CURRENT_TIMESTAMP,0)");
        catalog.synchronize();
        var today = statistics.today();
        var rows = statistics.report(today, today, "path");
        assertTrue(rows.contains(new LinkStatisticsService.Row("/reservoirs/test-lake", 0, 0)));
        assertTrue(rows.contains(new LinkStatisticsService.Row("/fish-list-type/test-fish", 0, 0)));
        statistics.record("/reservoirs/test-lake");
        scheduler.writeSitemap(folder);
        assertTrue(llms.document().contains("**1 водоем**"));
        assertTrue(llms.document().contains("**1 вид риба**"));
        String xml = Files.readString(folder.resolve("sitemap.xml"));
        assertTrue(xml.contains("https://carpmap.bg/reservoirs/test-lake</loc>"));
        assertTrue(xml.contains("https://carpmap.bg/fish-list-type/test-fish</loc>"));
        assertEquals(rows.size(), statistics.report(today, today, "path").size());
        assertEquals(1, statistics.report(today, today, "total").getFirst().totalViews());
        jdbc.update("DELETE FROM reservoirs WHERE url_name = 'test-lake'");
        catalog.synchronize();
        assertEquals(rows.size() - 1, statistics.report(today, today, "path").size());
    }

    @Test void contextStartsAndInitializesFeatureTables() {
        assertFalse(notice.current().visible());
        assertEquals(PageSeoCatalog.PAGES.size(), jdbc.queryForObject("SELECT COUNT(*) FROM carpmap2_page_seo", Integer.class));
        assertFalse(seo.get(SeoService.Kind.PAGE, "home").title().isBlank());
        assertEquals(PageSeoCatalog.PAGES.size(), jdbc.queryForObject("SELECT COUNT(*) FROM links", Integer.class));
    }
}