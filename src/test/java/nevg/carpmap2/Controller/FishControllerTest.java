package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Fish.AddFishDTO;
import nevg.carpmap2.Models.DTO.Fish.FishDetailsDTO;
import nevg.carpmap2.Models.DTO.Fish.FishListAllDTO;
import nevg.carpmap2.Models.DTO.Fish.SearchFishDTO;
import nevg.carpmap2.Service.FishListService;
import nevg.carpmap2.Service.IpAddressService;
import nevg.carpmap2.Utility.GetFishView;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FishControllerTest {

    @Mock
    private FishListService fishListService;

    @Mock
    private GetFishView getFishView;

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private FishController fishController;

    @Test
    void getFish_ShouldTrackIpLoadFishAndDelegateToGetFishView() {
        Page<FishListAllDTO> fishPage = new PageImpl<>(List.of(new FishListAllDTO()));
        ModelAndView expected = new ModelAndView("fish");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(fishListService.getAll(Pageable.unpaged())).thenReturn(fishPage);
        when(getFishView.getFish(Pageable.unpaged(), request, fishPage)).thenReturn(expected);

        ModelAndView result = fishController.getFish(Pageable.unpaged(), request);

        assertSame(expected, result);
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
        verify(fishListService).getAll(Pageable.unpaged());
        verify(getFishView).getFish(Pageable.unpaged(), request, fishPage);
    }

    @Test
    void addFishGet_ShouldReturnFishAddView() {
        ModelAndView result = fishController.addFish();

        assertEquals("fishAdd", result.getViewName());
    }

    @Test
    void addFishPost_ShouldReturnFishAddWithExistingName_WhenFishNameAlreadyExists() {
        AddFishDTO addFishDTO = new AddFishDTO();
        addFishDTO.setName("Carp");
        when(fishListService.checkName("Carp")).thenReturn(true);

        ModelAndView result = fishController.addFish(addFishDTO, bindingResult, userDetails);

        assertEquals("fishAdd", result.getViewName());
        assertEquals(true, result.getModel().get("existingName"));
        verify(bindingResult, never()).hasErrors();
        verify(fishListService, never()).addFishList(addFishDTO, userDetails);
    }

    @Test
    void addFishPost_ShouldSaveFishAndRedirect_WhenNameDoesNotExistAndBindingHasNoErrors() {
        AddFishDTO addFishDTO = new AddFishDTO();
        addFishDTO.setName("Carp");
        when(fishListService.checkName("Carp")).thenReturn(false);
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView result = fishController.addFish(addFishDTO, bindingResult, userDetails);

        assertEquals("redirect:/fish-list-type/fishing-type", result.getViewName());
        verify(fishListService).addFishList(addFishDTO, userDetails);
    }

    @Test
    void addFishPost_ShouldReturnFishAdd_WhenBindingHasErrors() {
        AddFishDTO addFishDTO = new AddFishDTO();
        addFishDTO.setName("Carp");
        when(fishListService.checkName("Carp")).thenReturn(false);
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView result = fishController.addFish(addFishDTO, bindingResult, userDetails);

        assertEquals("fishAdd", result.getViewName());
        verify(fishListService, never()).addFishList(addFishDTO, userDetails);
    }

    @Test
    void getFishInformation_ShouldTrackIpAndReturnFishDetailsView() {
        FishDetailsDTO detailsDTO = new FishDetailsDTO();
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(fishListService.getFishListDetails("carp")).thenReturn(detailsDTO);

        ModelAndView result = fishController.getFishInformation("carp", request);

        assertEquals("fishDetails", result.getViewName());
        assertSame(detailsDTO, result.getModel().get("fishDetailsDTO"));
        verify(ipAddressService).checkIpAddressAndAddToDB("127.0.0.1");
    }

    @Test
    void deleteFishListDetails_ShouldDeleteAndRedirectToFishList() {
        ModelAndView result = fishController.deleteFishListDetails("carp");

        assertEquals("redirect:/fish-list-type/fishing-type", result.getViewName());
        verify(fishListService).deleteFishListDetails("carp");
    }

    @Test
    void modelAttributes_ShouldCreateEmptyDtos() {
        assertInstanceOf(AddFishDTO.class, fishController.addFishDTO());
        assertInstanceOf(SearchFishDTO.class, fishController.searchFishDTO());
    }
}
