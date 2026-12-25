package nevg.carpmap2.Utility;

import nevg.carpmap2.Service.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.userdetails.User;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ViewUtilitiesTest {
    @Test void fishSearchRetainsNavigationAndPage() {
        var page = Page.<nevg.carpmap2.Models.DTO.Fish.FishListAllDTO>empty();
        var view = new GetFishView().getFish(PageRequest.of(0, 9), new MockHttpServletRequest("GET", "/searchFishName"), page);
        assertEquals("fish", view.getViewName()); assertSame(page, view.getModel().get("allFishList"));
        assertEquals("/fish-list-type", view.getModel().get("currentUrl"));
    }
    @Test void reservoirViewHandlesUnknownTypesAndSearch() {
        var service = mock(ReservoirsService.class); var pageable = PageRequest.of(0, 9);
        var helper = new GetReservoirView(service); var request = new MockHttpServletRequest("GET", "/searchReservoir");
        assertEquals("errors/errorFindPage404", helper.getReservoirs("unknown", pageable, request).getViewName());
        when(service.getReservoirsByType("reservoirs", pageable)).thenReturn(Page.empty());
        var view = helper.getReservoirs("reservoirs", pageable, request);
        assertEquals("reservoirs", view.getViewName()); assertEquals("/reservoirs/reservoirsByType", view.getModel().get("currentUrl"));
    }
    @Test void homeRecordsGuestOrUserAndSelectsDistinctConsecutiveVideos() {
        var ip = mock(IpAddressService.class); when(ip.getIp()).thenReturn("127.0.0.1");
        var blog = mock(BlogService.class); when(blog.getBlogPackages()).thenReturn(List.of());
        var helper = new IpUtility(ip, blog); var request = new MockHttpServletRequest("GET", "/");
        var guest = helper.getAllIndexInfo(null, "192.0.2.1", request);
        var user = User.withUsername("test").password("test").roles("USER").build();
        var signedIn = helper.getAllIndexInfo(user, "192.0.2.2", request);
        verify(ip).checkIpAddressAndAddToDB("192.0.2.1"); verify(ip).checkIpAddressWhenUserLogin("test", "192.0.2.2");
        assertEquals("index", guest.getViewName()); assertNotEquals(guest.getModel().get("videoPath"), signedIn.getModel().get("videoPath"));
    }
}