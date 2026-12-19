package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.SearchDTO;
import nevg.carpmap2.Service.IpAddressService;
import nevg.carpmap2.Utility.IpUtility;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HomeControllerTest {

    @Mock
    private IpUtility ipUtility;

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private HomeController homeController;

    @Test
    void index_ShouldDelegateToIpUtilityWithUserDetailsRemoteAddressAndRequest() throws InterruptedException {
        ModelAndView expected = new ModelAndView("index");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getHeader("User-Agent")).thenReturn("JUnit");
        when(ipUtility.getAllIndexInfo(userDetails, "127.0.0.1", request)).thenReturn(expected);

        ModelAndView result = homeController.index(userDetails, request);

        assertSame(expected, result);
        verify(request).getHeader("User-Agent");
        verify(ipUtility).getAllIndexInfo(userDetails, "127.0.0.1", request);
    }

    @Test
    void searchDTO_ShouldReturnEmptySearchDTO() {
        assertInstanceOf(SearchDTO.class, homeController.searchDTO());
    }

    @Test
    void about_ShouldTrackIpAndReturnAboutViewWithModelAttributes() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/about");

        ModelAndView result = homeController.about(request);

        assertEquals("about", result.getViewName());
        assertEquals("/about", result.getModel().get("currentUrl"));
        assertEquals("navbar", result.getModel().get("navbar"));
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
    }

    @Test
    void cookiePolicy_ShouldReturnCookiePolicyView() {
        ModelAndView result = homeController.cookiePolicy();

        assertEquals("policy/cookiePolicy2", result.getViewName());
    }

    @Test
    void privacyPolicy_ShouldReturnPrivacyPolicyView() {
        ModelAndView result = homeController.privacyPolicy();

        assertEquals("policy/privacyPolicy2", result.getViewName());
    }

    @Test
    void siteMap_ShouldReturnSiteMapView() {
        ModelAndView result = homeController.siteMap();

        assertEquals("policy/siteMap", result.getViewName());
    }

    @Test
    void termsAndConditions_ShouldReturnTermsAndConditionsView() {
        ModelAndView result = homeController.termsAndConditions();

        assertEquals("policy/termsAndConditions", result.getViewName());
    }
}
