package nevg.carpmap2.Service;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SiteNoticeServiceTest {
    @Test
    void expandsExistingTitleWithoutLosingContent() {
        var jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:noticeUpgrade;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", ""));
        jdbc.execute("CREATE TABLE carpmap2_site_notice(id INT PRIMARY KEY, title VARCHAR(160) NOT NULL, explanation VARCHAR(1500), enabled BOOLEAN)");
        jdbc.update("INSERT INTO carpmap2_site_notice VALUES (1, 'old', '', TRUE)");
        var service = new SiteNoticeService(jdbc);
        service.initialize();
        assertEquals("old", service.current().title());
        service.save("а".repeat(500), "", true);
        assertEquals(500, service.current().title().length());
    }

    @Test
    void messageCanBeEnabledRenderedAndDisabledWithoutLosingItsText() {
        var datasource = new DriverManagerDataSource("jdbc:h2:mem:siteNoticeTest;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        var service = new SiteNoticeService(new JdbcTemplate(datasource));
        service.initialize();
        assertFalse(service.current().visible());

        String explanation = "Email: info@example.com, <script>alert(1)</script> <a href='https://carpmap.bg/about'>За нас</a> <a href='javascript:alert(1)'>X</a>";
        service.save("Важно съобщение 👉 <a href=\"/#home-poll\">Гласувайте тук</a>", explanation, true);
        service.initialize();
        var notice = service.current();
        assertTrue(notice.visible());
        assertEquals(explanation, notice.explanation());
        assertTrue(notice.parts().stream().anyMatch(part -> "mailto:info@example.com".equals(part.href())));

        var resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        var servletContext = new MockServletContext();
        var web = JakartaServletWebApplication.buildApplication(servletContext);
        var exchange = web.buildExchange(new MockHttpServletRequest(servletContext), new MockHttpServletResponse());
        var context = new WebContext(exchange, Locale.forLanguageTag("bg"), Map.of("siteNotice", notice));
        String html = engine.process("fragments/navbar", context);
        assertTrue(html.contains("Важно съобщение"));
        assertTrue(html.contains("href=\"/#home-poll\">Гласувайте тук</a>"));
        assertTrue(html.contains("href=\"https://carpmap.bg/about\""));
        assertFalse(html.contains("href=\"javascript:"));
        assertTrue(html.contains("mailto:info@example.com"));
        assertFalse(html.contains("<script>alert(1)</script>"));

        service.save(notice.title(), notice.explanation(), false);
        assertFalse(service.current().visible());
        assertEquals(explanation, service.current().explanation());
        var disabled = new WebContext(exchange, Locale.forLanguageTag("bg"), Map.of("siteNotice", service.current()));
        assertFalse(engine.process("fragments/navbar", disabled).contains("class=\"cm-site-notice\""));
    }
}