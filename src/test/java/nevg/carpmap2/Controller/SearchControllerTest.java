package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Fish.FishListAllDTO;
import nevg.carpmap2.Models.DTO.Fish.SearchFishDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirAllDTO;
import nevg.carpmap2.Models.DTO.SearchDTO;
import nevg.carpmap2.Service.FishListService;
import nevg.carpmap2.Service.ReservoirsService;
import nevg.carpmap2.Utility.GetFishView;
import nevg.carpmap2.Utility.GetReservoirView;
import nevg.carpmap2.Utility.IpUtility;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchControllerTest {

    @Mock
    private ReservoirsService reservoirsService;

    @Mock
    private IpUtility ipUtility;

    @Mock
    private GetReservoirView getReservoirView;

    @Mock
    private FishListService fishListService;

    @Mock
    private GetFishView getFishView;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private HttpServletRequest request;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private SearchController searchController;

    @Test
    void search_ShouldReturnReservoirsView_WhenReservoirsAreFound() throws Exception {
        SearchDTO searchDTO = searchDTO(" carp ");
        Page<ReservoirAllDTO> reservoirPage = new PageImpl<>(List.of(new ReservoirAllDTO()));
        when(bindingResult.hasErrors()).thenReturn(false);
        when(reservoirsService.searchReservoirs("carp", Pageable.unpaged())).thenReturn(reservoirPage);
        when(request.getRequestURI()).thenReturn("/search");

        ModelAndView result = searchController.search(userDetails, searchDTO, bindingResult, Pageable.unpaged(), request);

        assertEquals("reservoirs", result.getViewName());
        assertSame(reservoirPage, result.getModel().get("allReservoir"));
        assertEquals("/reservoirs/reservoirsByType", result.getModel().get("currentUrl"));
        assertEquals("navbar", result.getModel().get("navbar"));
    }

    @Test
    void search_ShouldReturnFishView_WhenReservoirsEmptyAndFishFound() throws Exception {
        SearchDTO searchDTO = searchDTO("carp");
        Page<ReservoirAllDTO> emptyReservoirs = Page.empty();
        Page<FishListAllDTO> fishPage = new PageImpl<>(List.of(new FishListAllDTO()));
        ModelAndView expected = new ModelAndView("fish");
        when(bindingResult.hasErrors()).thenReturn(false);
        when(reservoirsService.searchReservoirs("carp", Pageable.unpaged())).thenReturn(emptyReservoirs);
        when(fishListService.searchFish("carp", Pageable.unpaged())).thenReturn(fishPage);
        when(getFishView.getFish(Pageable.unpaged(), request, fishPage)).thenReturn(expected);

        ModelAndView result = searchController.search(userDetails, searchDTO, bindingResult, Pageable.unpaged(), request);

        assertSame(expected, result);
    }

    @Test
    void search_ShouldReturnIndexWithBadCredentials_WhenNothingFound() throws Exception {
        SearchDTO searchDTO = searchDTO("missing");
        ModelAndView indexView = new ModelAndView("index");
        when(bindingResult.hasErrors()).thenReturn(false);
        when(reservoirsService.searchReservoirs("missing", Pageable.unpaged())).thenReturn(Page.empty());
        when(fishListService.searchFish("missing", Pageable.unpaged())).thenReturn(Page.empty());
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(ipUtility.getAllIndexInfo(userDetails, "127.0.0.1", request)).thenReturn(indexView);

        ModelAndView result = searchController.search(userDetails, searchDTO, bindingResult, Pageable.unpaged(), request);

        assertSame(indexView, result);
        assertEquals(true, result.getModel().get("bad_credentials"));
    }

    @Test
    void searchReservoir_ShouldReturnRefererTypeView_WhenValidationHasErrorsAndRefererContainsType() {
        SearchDTO searchDTO = searchDTO("bad");
        ModelAndView expected = new ModelAndView("reservoirs");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(request.getHeader("referer")).thenReturn("http://localhost/reservoirs/reservoirsByType/private_reservoir");
        when(getReservoirView.getReservoirs("private_reservoir", Pageable.unpaged(), request)).thenReturn(expected);

        ModelAndView result = searchController.searchReservoir(request, searchDTO, bindingResult, Pageable.unpaged());

        assertSame(expected, result);
    }

    @Test
    void searchReservoir_ShouldRedirectDefault_WhenNoSearchResultAndNoReferer() {
        SearchDTO searchDTO = searchDTO("bad");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(request.getHeader("referer")).thenReturn(null);

        ModelAndView result = searchController.searchReservoir(request, searchDTO, bindingResult, Pageable.unpaged());

        assertEquals("redirect:/reservoirs/reservoirsByType/reservoirs", result.getViewName());
    }

    @Test
    void searchFishType_ShouldSearchFishAndReturnFishView() {
        SearchFishDTO searchFishDTO = new SearchFishDTO();
        searchFishDTO.setName("carp");
        Page<FishListAllDTO> fishPage = new PageImpl<>(List.of(new FishListAllDTO()));
        ModelAndView expected = new ModelAndView("fish");
        when(fishListService.searchFish("carp", Pageable.unpaged())).thenReturn(fishPage);
        when(getFishView.getFish(Pageable.unpaged(), request, fishPage)).thenReturn(expected);

        ModelAndView result = searchController.searchFishType(searchFishDTO, bindingResult, Pageable.unpaged(), request);

        assertSame(expected, result);
    }

    @Test
    void modelAttributes_ShouldCreateEmptyDtos() {
        assertInstanceOf(SearchDTO.class, searchController.searchDTO());
        assertInstanceOf(SearchFishDTO.class, searchController.searchFish());
    }

    private static SearchDTO searchDTO(String reservoir) {
        SearchDTO searchDTO = new SearchDTO();
        searchDTO.setReservoir(reservoir);
        return searchDTO;
    }
}
