package nevg.carpmap2.Controller;

import nevg.carpmap2.Service.IpAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegulationsFishingControllerTest {

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private RegulationsFishingController regulationsFishingController;

    @Test
    void nightFishing_ShouldReturnNightFishingViewWithNavbarAndCurrentUrl() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/fishing/noshten-ribolov-2026");

        ModelAndView result = regulationsFishingController.nightFishing(request);

        assertEquals("regulations/nightFishing", result.getViewName());
        assertEquals("navbar", result.getModel().get("navbar"));
        assertEquals("/fishing/noshten-ribolov-2026", result.getModel().get("currentUrl"));
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
        verify(request).getSession(true);
    }

    @Test
    void banFishing_ShouldReturnBanFishingViewWithNavbarAndCurrentUrl() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/fishing/zabrana-za-ribolov-2026");

        ModelAndView result = regulationsFishingController.banFishing(request);

        assertEquals("regulations/banFishing2026", result.getViewName());
        assertEquals("navbar", result.getModel().get("navbar"));
        assertEquals("/fishing/zabrana-za-ribolov-2026", result.getModel().get("currentUrl"));
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
        verify(request).getSession(true);
    }
}
