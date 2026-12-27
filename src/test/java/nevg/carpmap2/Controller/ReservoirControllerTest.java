package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Reservoirs.CountryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.EditGalleryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.FishNameDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirEditGalleryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirPostGalleryDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsAddDTO;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsEditDTO;
import nevg.carpmap2.Repository.ReservoirRepository;
import nevg.carpmap2.Service.CountryService;
import nevg.carpmap2.Service.FishService;
import nevg.carpmap2.Service.PictureService;
import nevg.carpmap2.Service.ReservoirsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UnsupportedEncodingException;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservoirControllerTest {

    @Mock
    private ReservoirsService reservoirsService;

    @Mock
    private FishService fishService;

    @Mock
    private CountryService countryService;

    @Mock
    private PictureService pictureService;

    @Mock
    private ReservoirRepository reservoirRepository;

    @Mock
    private UserDetails userDetails;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private RedirectAttributes redirectAttributes;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private ReservoirController reservoirController;

    @Test
    void delete_ShouldDeleteReservoir_WhenUserIsAdmin() {
        givenRole("ROLE_ADMIN");

        ModelAndView result = reservoirController.delete(1L, userDetails);

        assertEquals("redirect:/reservoirs/reservoirsByType/reservoirs", result.getViewName());
        verify(reservoirsService).deleteReservoir(1L);
    }

    @Test
    void delete_ShouldOnlyRedirect_WhenUserIsNotAdmin() {
        givenRole("ROLE_USER");

        ModelAndView result = reservoirController.delete(1L, userDetails);

        assertEquals("redirect:/reservoirs/reservoirsByType/reservoirs", result.getViewName());
        verify(reservoirsService, never()).deleteReservoir(1L);
    }

    @Test
    void reservoirsEditGet_ShouldReturnEditViewWithLists_WhenAdminAndReservoirExists() {
        givenRole("ROLE_ADMIN");
        ReservoirsEditDTO editDTO = new ReservoirsEditDTO();
        List<FishNameDTO> fishNames = List.of(new FishNameDTO());
        List<CountryDTO> countries = List.of(new CountryDTO());
        when(reservoirsService.findReservoirToEdit(1L)).thenReturn(editDTO);
        when(fishService.getAllFishName()).thenReturn(fishNames);
        when(countryService.getAllCountry()).thenReturn(countries);

        ModelAndView result = reservoirController.reservoirsEdit(1L, userDetails);

        assertEquals("reservoirEdit", result.getViewName());
        assertSame(editDTO, result.getModel().get("reservoirsEditDTO"));
        assertSame(fishNames, result.getModel().get("fishTypeNonExist"));
        assertSame(countries, result.getModel().get("allCountry"));
    }

    @Test
    void reservoirsEditGet_ShouldReturnError_WhenAdminAndReservoirMissing() {
        givenRole("ROLE_ADMIN");
        when(reservoirsService.findReservoirToEdit(1L)).thenReturn(null);

        ModelAndView result = reservoirController.reservoirsEdit(1L, userDetails);

        assertEquals("errors/errorFindPage", result.getViewName());
    }

    @Test
    void reservoirsEditGet_ShouldReturnIndex_WhenUserIsNotAdmin() {
        givenRole("ROLE_USER");

        ModelAndView result = reservoirController.reservoirsEdit(1L, userDetails);

        assertEquals("index", result.getViewName());
        verify(reservoirsService, never()).findReservoirToEdit(1L);
    }

    @Test
    void reservoirsEditPost_ShouldRedirectToEditedReservoir_WhenServiceReturnsUrlName() throws UnsupportedEncodingException {
        ReservoirsEditDTO editDTO = new ReservoirsEditDTO();
        editDTO.setName("Lake");
        when(bindingResult.hasErrors()).thenReturn(false);
        when(reservoirsService.editReservoir(editDTO, userDetails)).thenReturn("lake");

        givenRole("ROLE_ADMIN");
        ModelAndView result = reservoirController.reservoirsEdit(1L, editDTO, bindingResult, userDetails,
                new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap());

        assertEquals("redirect:/reservoirs/lake", result.getViewName());
    }

    @Test
    void reservoirsEditPost_ShouldReturnError_WhenServiceReturnsEmptyUrl() throws UnsupportedEncodingException {
        ReservoirsEditDTO editDTO = new ReservoirsEditDTO();
        when(bindingResult.hasErrors()).thenReturn(false);
        when(reservoirsService.editReservoir(editDTO, userDetails)).thenReturn("");

        givenRole("ROLE_ADMIN");
        ModelAndView result = reservoirController.reservoirsEdit(1L, editDTO, bindingResult, userDetails,
                new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap());

        assertEquals("errors/errorFindPage", result.getViewName());
    }

    @Test
    void reservoirsEditPost_ShouldReturnEditViewWithNameExisting_WhenServiceReportsExistingName() throws UnsupportedEncodingException {
        ReservoirsEditDTO editDTO = new ReservoirsEditDTO();
        List<FishNameDTO> fishNames = List.of(new FishNameDTO());
        List<CountryDTO> countries = List.of(new CountryDTO());
        when(bindingResult.hasErrors()).thenReturn(false);
        when(reservoirsService.editReservoir(editDTO, userDetails)).thenReturn("existing name");
        when(reservoirsService.findReservoirToEdit(1L)).thenReturn(new ReservoirsEditDTO());
        when(fishService.getAllFishName()).thenReturn(fishNames);
        when(countryService.getAllCountry()).thenReturn(countries);

        givenRole("ROLE_ADMIN");
        ModelAndView result = reservoirController.reservoirsEdit(1L, editDTO, bindingResult, userDetails,
                new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap());

        assertEquals("reservoirEdit", result.getViewName());
        verify(bindingResult).rejectValue("name", "duplicate", "Вече има водоем с това име или уеб адрес.");
        assertSame(fishNames, result.getModel().get("fishTypeNonExist"));
        assertSame(countries, result.getModel().get("allCountry"));
    }

    @Test
    void reservoirsEditPost_ShouldReturnEditView_WhenBindingHasErrors() throws UnsupportedEncodingException {
        ReservoirsEditDTO editDTO = new ReservoirsEditDTO();
        when(bindingResult.hasErrors()).thenReturn(true);
        when(reservoirsService.findReservoirToEdit(1L)).thenReturn(new ReservoirsEditDTO());

        givenRole("ROLE_ADMIN");
        ModelAndView result = reservoirController.reservoirsEdit(1L, editDTO, bindingResult, userDetails,
                new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap());

        assertEquals("reservoirEdit", result.getViewName());
        assertEquals(1L, editDTO.getId());
        verify(reservoirsService, never()).editReservoir(editDTO, userDetails);
    }

    @Test
    void editGallery_ShouldReturnGalleryStats_WhenUserIsAdmin() {
        givenRole("ROLE_ADMIN");
        List<ReservoirEditGalleryDTO> pictures = List.of(new ReservoirEditGalleryDTO(), new ReservoirEditGalleryDTO());
        when(reservoirsService.getAllGalleryImage(1L)).thenReturn(pictures);

        ModelAndView result = reservoirController.editGallery(1L, userDetails);

        assertEquals("reservoirEditGallery", result.getViewName());
        assertEquals(1L, result.getModel().get("idRes"));
        assertEquals(2, result.getModel().get("numberPictures"));
        assertEquals(10, result.getModel().get("remain"));
        assertSame(pictures, result.getModel().get("reservoirEditGalleryDTO"));
    }

    @Test
    void editGallery_ShouldReturnGalleryViewWithoutLoadingImages_WhenUserIsNotAdmin() {
        givenRole("ROLE_USER");

        ModelAndView result = reservoirController.editGallery(1L, userDetails);

        assertEquals("reservoirEditGallery", result.getViewName());
        verify(reservoirsService, never()).getAllGalleryImage(1L);
    }

    @Test
    void uploadPicture_ShouldAddFlashAttribute_WhenPicturesAreMissing() {
        givenRole("ROLE_ADMIN");

        ModelAndView result = reservoirController.uploadPicture(1L, List.of(), userDetails, redirectAttributes);

        assertEquals("redirect:/reservoirs/gallery/1", result.getViewName());
        verify(redirectAttributes).addFlashAttribute("fileNotFound", true);
        verify(pictureService, never()).uploadImages(1L, List.of());
    }

    @Test
    void uploadPicture_ShouldUploadImages_WhenUserIsAdminAndPicturesExist() {
        givenRole("ROLE_ADMIN");
        List<MultipartFile> pictures = List.of(multipartFile);
        when(multipartFile.isEmpty()).thenReturn(false);
        when(pictureService.uploadImages(1L, pictures)).thenReturn("pictures uploaded successfully");

        ModelAndView result = reservoirController.uploadPicture(1L, pictures, userDetails, redirectAttributes);

        assertEquals("redirect:/reservoirs/gallery/1", result.getViewName());
        verify(pictureService).uploadImages(1L, pictures);
        verify(redirectAttributes).addFlashAttribute("gallerySuccess", "Снимките са качени успешно.");
    }

    @Test
    void uploadPicture_ShouldNotUploadImages_WhenUserIsNotAdmin() {
        givenRole("ROLE_USER");
        List<MultipartFile> pictures = List.of(multipartFile);
        when(multipartFile.isEmpty()).thenReturn(false);

        ModelAndView result = reservoirController.uploadPicture(1L, pictures, userDetails, redirectAttributes);

        assertEquals("redirect:/reservoirs/gallery/1", result.getViewName());
        verify(pictureService, never()).uploadImages(1L, pictures);
    }

    @Test
    void galleryEditPost_ShouldRedirectReservoirs() {
        ModelAndView result = reservoirController.reservoirsEdit(1L, new EditGalleryDTO(), bindingResult, userDetails);

        assertEquals("redirect:/reservoirs/", result.getViewName());
    }

    @Test
    void deleteImage_ShouldRedirectGallery_WhenDeleteIsSuccessful() {
        when(pictureService.deleteImage(2L, 1L)).thenReturn("Delete successful");

        ModelAndView result = reservoirController.deleteImage(2L, 1L);

        assertEquals("redirect:/reservoirs/gallery/1", result.getViewName());
    }

    @Test
    void deleteImage_ShouldReturn404_WhenDeleteFails() {
        when(pictureService.deleteImage(2L, 1L)).thenReturn("Missing image");

        ModelAndView result = reservoirController.deleteImage(2L, 1L);

        assertEquals("errors/errorFindPage404", result.getViewName());
    }

    @Test
    void modelAttributes_ShouldCreateEmptyDtos() {
        assertInstanceOf(ReservoirsAddDTO.class, reservoirController.reservoirsAddDTO());
        assertInstanceOf(ReservoirEditGalleryDTO.class, reservoirController.reservoirEditGalleryDTO());
        assertInstanceOf(ReservoirPostGalleryDTO.class, reservoirController.reservoirPostGalleryDTO());
        assertInstanceOf(EditGalleryDTO.class, reservoirController.galleryDTO());
    }

    private void givenRole(String role) {
        doReturn(authorities(role)).when(userDetails).getAuthorities();
    }

    private static Collection<? extends GrantedAuthority> authorities(String role) {
        return List.of(new SimpleGrantedAuthority(role));
    }
}
