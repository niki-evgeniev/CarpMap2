package nevg.carpmap2.Interceptor;

import nevg.carpmap2.Controller.DonateController;
import nevg.carpmap2.Service.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.ModelAndView;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SiteFeaturesInterceptorsTest {
    @Test void recordsOnlySuccessfulPublicHtmlRequests() throws Exception {
        var service = mock(LinkStatisticsService.class);
        var interceptor = new LinkStatisticsInterceptor(service);
        var handler = new HandlerMethod(new DonateController(), DonateController.class.getMethod("donate"));
        var request = new MockHttpServletRequest("GET", "/donate");
        var response = new MockHttpServletResponse(); response.setContentType("text/html;charset=UTF-8");
        interceptor.afterCompletion(request, response, handler, null);
        verify(service).record("/donate");
        request.addUserRole("ADMIN"); interceptor.afterCompletion(request, response, handler, null);
        request = new MockHttpServletRequest("GET", "/donate"); request.setParameter("diagramOnly", "true"); interceptor.afterCompletion(request, response, handler, null);
        response.setStatus(404); interceptor.afterCompletion(new MockHttpServletRequest("GET", "/donate"), response, handler, null);
        verifyNoMoreInteractions(service);
    }
    @Test void noticeIsAddedToViewsButNotRedirects() {
        var service = mock(SiteNoticeService.class);
        var notice = new SiteNoticeService.Notice("Title", "Body", true);
        when(service.current()).thenReturn(notice);
        var interceptor = new SiteNoticeInterceptor(service);
        var request = new MockHttpServletRequest(); var response = new MockHttpServletResponse();
        var view = new ModelAndView("about"); interceptor.postHandle(request, response, null, view);
        assertEquals(notice, view.getModel().get("siteNotice"));
        interceptor.postHandle(request, response, null, new ModelAndView("redirect:/"));
        interceptor.postHandle(request, response, null, null);
        verify(service).current();
    }
    @Test void seoUsesCanonicalPagesAndSynchronizesNewEntities() {
        var service = mock(SeoService.class);
        var seo = new SeoService.Seo("title", "description", "", "", true, null);
        when(service.get(SeoService.Kind.PAGE, "about")).thenReturn(seo);
        var interceptor = new SeoInterceptor(service);
        var view = new ModelAndView("about");
        interceptor.postHandle(new MockHttpServletRequest("GET", "/about"), new MockHttpServletResponse(), null, view);
        assertEquals(seo, view.getModel().get("pageSeo")); assertEquals("https://carpmap.bg/about", view.getModel().get("seoCanonical"));
        interceptor.postHandle(new MockHttpServletRequest("POST", "/fish-list-type/add/adding-fish"), new MockHttpServletResponse(), null, new ModelAndView("redirect:/fish-list-type/fishing-type"));
        verify(service).synchronize();
    }
}