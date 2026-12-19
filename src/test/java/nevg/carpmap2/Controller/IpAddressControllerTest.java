package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Ip.AllIpDTO;
import nevg.carpmap2.Models.DTO.Ip.SearchIpDTO;
import nevg.carpmap2.Service.IpAddressService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IpAddressControllerTest {

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private IpAddressController ipAddressController;

    @Test
    void showByType_ShouldUseFindOnlyUsedByUser_WhenTypeIsFindByUser() {
        Page<AllIpDTO> page = ipPage();
        when(ipAddressService.findOnlyUsedByUser(Pageable.unpaged(), "findByUser")).thenReturn(page);

        ModelAndView result = ipAddressController.showByType(Pageable.unpaged(), "findByUser");

        assertEquals("ipAddress", result.getViewName());
        assertSame(page, result.getModel().get("allIps"));
        assertEquals("findByUser", result.getModel().get("type"));
    }

    @Test
    void showByType_ShouldUseThirtyDaysAgoSearch_WhenTypeIsThirtyDaysAgo() {
        Page<AllIpDTO> page = ipPage();
        when(ipAddressService.findThirtyDaysAgo(Pageable.unpaged(), "thirtyDaysAgo")).thenReturn(page);

        ModelAndView result = ipAddressController.showByType(Pageable.unpaged(), "thirtyDaysAgo");

        assertSame(page, result.getModel().get("allIps"));
        verify(ipAddressService).findThirtyDaysAgo(Pageable.unpaged(), "thirtyDaysAgo");
    }

    @Test
    void showByType_ShouldUseLastDaySearch_WhenTypeIsLastDay() {
        Page<AllIpDTO> page = ipPage();
        when(ipAddressService.findLastDay(Pageable.unpaged(), "lastDay")).thenReturn(page);

        ModelAndView result = ipAddressController.showByType(Pageable.unpaged(), "lastDay");

        assertSame(page, result.getModel().get("allIps"));
        verify(ipAddressService).findLastDay(Pageable.unpaged(), "lastDay");
    }

    @Test
    void showByType_ShouldUseNewForTodaySearch_WhenTypeIsNewForToday() {
        Page<AllIpDTO> page = ipPage();
        when(ipAddressService.findNewForToday(Pageable.unpaged(), "newForToday")).thenReturn(page);

        ModelAndView result = ipAddressController.showByType(Pageable.unpaged(), "newForToday");

        assertSame(page, result.getModel().get("allIps"));
        verify(ipAddressService).findNewForToday(Pageable.unpaged(), "newForToday");
    }

    @Test
    void showByType_ShouldUseBannedSearch_WhenTypeIsBanned() {
        Page<AllIpDTO> page = ipPage();
        when(ipAddressService.findAllBanned(Pageable.unpaged(), "banned")).thenReturn(page);

        ModelAndView result = ipAddressController.showByType(Pageable.unpaged(), "banned");

        assertSame(page, result.getModel().get("allIps"));
        verify(ipAddressService).findAllBanned(Pageable.unpaged(), "banned");
    }

    @Test
    void showByType_ShouldUseAllIpAddresses_WhenTypeIsUnknown() {
        Page<AllIpDTO> page = ipPage();
        when(ipAddressService.getAllIpsAddress(Pageable.unpaged())).thenReturn(page);

        ModelAndView result = ipAddressController.showByType(Pageable.unpaged(), "all");

        assertSame(page, result.getModel().get("allIps"));
        assertEquals("all", result.getModel().get("type"));
        verify(ipAddressService).getAllIpsAddress(Pageable.unpaged());
    }

    @Test
    void searchIp_ShouldSearchByIp_WhenBindingHasNoErrors() {
        SearchIpDTO searchIpDTO = new SearchIpDTO();
        Page<AllIpDTO> page = ipPage();
        when(bindingResult.hasErrors()).thenReturn(false);
        when(ipAddressService.findByIpAddress(Pageable.unpaged(), searchIpDTO)).thenReturn(page);

        ModelAndView result = ipAddressController.searchIp(searchIpDTO, bindingResult, Pageable.unpaged());

        assertEquals("ipAddress", result.getViewName());
        assertEquals("all", result.getModel().get("type"));
        assertSame(page, result.getModel().get("allIps"));
        verify(ipAddressService).findByIpAddress(Pageable.unpaged(), searchIpDTO);
    }

    @Test
    void searchIp_ShouldReturnAllIps_WhenBindingHasErrors() {
        SearchIpDTO searchIpDTO = new SearchIpDTO();
        Page<AllIpDTO> page = ipPage();
        when(bindingResult.hasErrors()).thenReturn(true);
        when(ipAddressService.getAllIpsAddress(Pageable.unpaged())).thenReturn(page);

        ModelAndView result = ipAddressController.searchIp(searchIpDTO, bindingResult, Pageable.unpaged());

        assertSame(page, result.getModel().get("allIps"));
        verify(ipAddressService, never()).findByIpAddress(Pageable.unpaged(), searchIpDTO);
    }

    @Test
    void searchIpDTO_ShouldReturnEmptySearchIpDTO() {
        assertInstanceOf(SearchIpDTO.class, ipAddressController.searchIpDTO());
    }

    @Test
    void banIp_ShouldRedirectToAllIps_WhenBanSucceeds() {
        when(ipAddressService.banIp(1L)).thenReturn(true);

        ModelAndView result = ipAddressController.banIp(1L);

        assertEquals("redirect:/admin/ip/all", result.getViewName());
        verify(ipAddressService).banIp(1L);
    }

    @Test
    void banIp_ShouldReturnErrorView_WhenBanFails() {
        when(ipAddressService.banIp(1L)).thenReturn(false);

        ModelAndView result = ipAddressController.banIp(1L);

        assertEquals("errors/errorFindPage", result.getViewName());
    }

    @Test
    void unbanIp_ShouldRedirectToAllIps_WhenUnbanSucceeds() {
        when(ipAddressService.unbanIp(1L)).thenReturn(true);

        ModelAndView result = ipAddressController.unbanIp(1L);

        assertEquals("redirect:/admin/ip/all", result.getViewName());
        verify(ipAddressService).unbanIp(1L);
    }

    @Test
    void unbanIp_ShouldReturnErrorView_WhenUnbanFails() {
        when(ipAddressService.unbanIp(1L)).thenReturn(false);

        ModelAndView result = ipAddressController.unbanIp(1L);

        assertEquals("errors/errorFindPage", result.getViewName());
    }

    private static Page<AllIpDTO> ipPage() {
        return new PageImpl<>(List.of(new AllIpDTO()));
    }
}
