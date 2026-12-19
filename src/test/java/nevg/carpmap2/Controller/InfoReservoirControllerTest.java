package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.ReservoirInfoDTO;
import nevg.carpmap2.Models.DTO.SearchDTO;
import nevg.carpmap2.Service.InformationService;
import nevg.carpmap2.Service.IpAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InfoReservoirControllerTest {

    @Mock
    private InformationService informationService;

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private InfoReservoirController infoReservoirController;

    @Test
    void getInfo_ShouldReturnInformationViewWithReservoirInfoCurrentUrlAndNavbar() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ReservoirInfoDTO> infoPage = new PageImpl<>(List.of(new ReservoirInfoDTO()));
        when(request.getRequestURI()).thenReturn("/info");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(informationService.getAllInformation(pageable)).thenReturn(infoPage);

        ModelAndView result = infoReservoirController.getInfo(pageable, request);

        assertEquals("information", result.getViewName());
        assertSame(infoPage, result.getModel().get("infoReservoirsDetails"));
        assertEquals("/info", result.getModel().get("currentUrl"));
        assertEquals("navbar", result.getModel().get("navbar"));
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
        verify(informationService).getAllInformation(pageable);
    }

    @Test
    void getInfo_ShouldReturnInformationView_WhenInformationPageIsEmpty() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ReservoirInfoDTO> emptyPage = Page.empty(pageable);
        when(request.getRequestURI()).thenReturn("/info");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(informationService.getAllInformation(pageable)).thenReturn(emptyPage);

        ModelAndView result = infoReservoirController.getInfo(pageable, request);

        assertEquals("information", result.getViewName());
        assertSame(emptyPage, result.getModel().get("infoReservoirsDetails"));
        assertEquals("/info", result.getModel().get("currentUrl"));
        assertEquals("navbar", result.getModel().get("navbar"));
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
    }

    @Test
    void searchDTO_ShouldReturnEmptySearchDTO() {
        assertInstanceOf(SearchDTO.class, infoReservoirController.searchDTO());
    }
}
