package nevg.carpmap2.Controller;

import nevg.carpmap2.Service.*;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SettingsControllersTest {
    @Test void donationPageUsesCorrectTemplate() {
        assertEquals("cryptoDonate", new DonateController().donate().getViewName());
    }
    @Test void linkPeriodsAndTotalsAreCorrect() {
        var service = mock(LinkStatisticsService.class);
        var today = LocalDate.of(2026, 12, 21);
        when(service.today()).thenReturn(today);
        when(service.report(any(), any(), anyString())).thenReturn(List.of(new LinkStatisticsService.Row("/", 3, 10), new LinkStatisticsService.Row("/info", 5, 15)));
        var controller = new LinkStatisticsController(service);
        for (String period : List.of("today", "yesterday", "dayBefore", "week", "month", "custom", "unknown")) {
            var model = new ExtendedModelMap();
            assertEquals("admin-links", controller.links(period, today.plusDays(2), today.plusDays(3), "invalid", model));
            assertEquals(8L, model.get("periodViews"));
            assertEquals(25L, model.get("totalViews"));
            assertEquals("period", model.get("sort"));
            LocalDate expected = switch (period) { case "yesterday" -> today.minusDays(1); case "dayBefore" -> today.minusDays(2); case "week" -> today.minusDays(6); case "month" -> today.minusDays(29); default -> today; };
            assertEquals(expected, model.get("from"));
        }
        verify(service).report(today.minusDays(6), today, "period");
    }
    @Test void messageEditLoadsStoredValuesAndRejectsEmptyEnabledMessage() {
        var service = mock(SiteNoticeService.class);
        when(service.current()).thenReturn(new SiteNoticeService.Notice("Title", "Body", true));
        var controller = new SiteNoticeController(service);
        var model = new ExtendedModelMap();
        assertEquals("admin-site-notice", controller.edit(model));
        var form = (SiteNoticeController.NoticeForm) model.get("noticeForm");
        assertEquals("Title", form.getTitle()); assertTrue(form.isEnabled());
        form.setTitle(""); form.setExplanation("");
        var errors = new BeanPropertyBindingResult(form, "noticeForm");
        assertEquals("admin-site-notice", controller.save(form, errors, new RedirectAttributesModelMap()));
        assertTrue(errors.hasErrors()); verify(service, never()).save(anyString(), anyString(), anyBoolean());
        form.setEnabled(false); form.setExplanation("Saved text");
        assertEquals("redirect:/admin/settings/message", controller.save(form, new BeanPropertyBindingResult(form, "noticeForm"), new RedirectAttributesModelMap()));
        verify(service).save("", "Saved text", false);
    }
    @Test void seoControllerRejectsInvalidImageAndAllowsSavingAndResetting() {
        var service = mock(SeoService.class);
        when(service.name(SeoService.Kind.PAGE, "about")).thenReturn("About");
        when(service.path(SeoService.Kind.PAGE, "about")).thenReturn("/about");
        var controller = new SeoController(service);
        var model = new ExtendedModelMap();
        assertEquals("seo-edit", controller.save("page", "about", "Title", "Description", "", "javascript:alert(1)", "save", model, new RedirectAttributesModelMap()));
        assertNotNull(model.get("seoError")); verify(service, never()).save(any(), anyString(), any(), anyBoolean());
        assertEquals("redirect:/admin/settings/seo/{kind}/{slug}", controller.save("page", "about", "Title", "Description", "", "https://example.com/image.jpg", "save", new ExtendedModelMap(), new RedirectAttributesModelMap()));
        verify(service).save(eq(SeoService.Kind.PAGE), eq("about"), any(), eq(true));
        controller.save("page", "about", "", "", "", "", "reset", new ExtendedModelMap(), new RedirectAttributesModelMap());
        verify(service).reset(SeoService.Kind.PAGE, "about");
    }
}