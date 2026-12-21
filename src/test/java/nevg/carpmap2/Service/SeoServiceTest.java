package nevg.carpmap2.Service;

import nevg.carpmap2.Controller.SeoController;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.springframework.ui.ExtendedModelMap;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

class SeoServiceTest {
    @Test
    void initializesEditsRestoresAndRendersSeoSettings() {
        var jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:seoTest;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", ""));
        jdbc.execute("CREATE TABLE reservoirs(id BIGINT PRIMARY KEY, name VARCHAR(100), url_name VARCHAR(100), load_from_disk BOOLEAN, main_url_from_disk VARCHAR(200), main_url_image VARCHAR(200))");
        jdbc.execute("CREATE TABLE fish_list(id BIGINT PRIMARY KEY, name VARCHAR(100), url_name VARCHAR(100), image_url VARCHAR(200))");
        jdbc.update("INSERT INTO reservoirs VALUES (1,'Тест','test',TRUE,'/images/test.jpg',NULL)");
        jdbc.update("INSERT INTO fish_list VALUES (1,'Шаран','carp','https://example.com/carp.jpg')");
        var service = new SeoService(jdbc);
        service.initialize();
        var initial = service.get(SeoService.Kind.RESERVOIR, "test");
        assertFalse(initial.manuallyEdited());
        assertEquals("https://carpmap.bg/images/test.jpg", initial.imageUrl());
        assertEquals("https://example.com/carp.jpg", service.get(SeoService.Kind.FISH, "carp").imageUrl());
        assertEquals(2 + PageSeoCatalog.PAGES.size(), service.all().size());
        service.save(SeoService.Kind.RESERVOIR, "test", new SeoService.Seo("Custom title", "Custom description", "keywords", "https://example.com/image.jpg", true, null), true);
        service.synchronize();
        assertTrue(service.get(SeoService.Kind.RESERVOIR, "test").manuallyEdited());
        assertEquals("Custom title", service.get(SeoService.Kind.RESERVOIR, "test").title());

        service.save(SeoService.Kind.PAGE, "about", new SeoService.Seo("Custom about", "Custom page description", "keywords", "https://example.com/image.jpg", true, null), true);
        assertEquals("Custom about", service.get(SeoService.Kind.PAGE, "about").title());
        service.reset(SeoService.Kind.PAGE, "about");
        assertFalse(service.get(SeoService.Kind.PAGE, "about").manuallyEdited());
        var controller = new SeoController(service);
        var model = new ExtendedModelMap();
        String view = controller.list(model);
        assertTrue(render(view, model).contains("Custom title"));
        model = new ExtendedModelMap();
        view = controller.edit("reservoir", "test", model);
        assertTrue(render(view, model).contains("Custom description"));

        service.reset(SeoService.Kind.RESERVOIR, "test");
        assertEquals(initial.title(), service.get(SeoService.Kind.RESERVOIR, "test").title());
        assertFalse(service.get(SeoService.Kind.RESERVOIR, "test").manuallyEdited());
        jdbc.update("INSERT INTO fish_list VALUES (2,'Амур','amur','/images/amur.jpg')");
        service.synchronize();
        assertEquals(3 + PageSeoCatalog.PAGES.size(), service.all().size());
    }

    private String render(String view, ExtendedModelMap model) {
        var resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/"); resolver.setSuffix(".html"); resolver.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine(); engine.setTemplateResolver(resolver);
        var servletContext = new MockServletContext();
        var web = JakartaServletWebApplication.buildApplication(servletContext);
        var context = new WebContext(web.buildExchange(new MockHttpServletRequest(servletContext), new MockHttpServletResponse()), Locale.forLanguageTag("bg"), model);
        return engine.process(view, context);
    }
}