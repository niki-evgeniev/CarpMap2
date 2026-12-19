package nevg.carpmap2.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnnouncedControllerTest {

    private final AnnouncedController announcedController = new AnnouncedController();

    @Test
    void getAnnounced_ShouldReturnAnnouncedViewWithCurrentUrl() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/announced");

        ModelAndView result = announcedController.getAnnounced(request);

        assertEquals("announced", result.getViewName());
        assertEquals("/announced", result.getModel().get("currentUrl"));
        verify(request).getRequestURI();
    }
}
