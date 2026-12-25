package nevg.carpmap2;

import nevg.carpmap2.Service.*;
import org.junit.jupiter.api.Test;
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
    @Test void contextStartsAndInitializesFeatureTables() {
        assertFalse(notice.current().visible());
        assertEquals(PageSeoCatalog.PAGES.size(), jdbc.queryForObject("SELECT COUNT(*) FROM carpmap2_page_seo", Integer.class));
        assertFalse(seo.get(SeoService.Kind.PAGE, "home").title().isBlank());
        assertNotNull(jdbc.queryForObject("SELECT COUNT(*) FROM links", Integer.class));
    }
}