package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Profile.ProfileEditDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileInfoDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileNewPasswordDTO;
import nevg.carpmap2.Models.DTO.Users.ErrorRegister;
import nevg.carpmap2.Service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
class ProfileControllerTest {

    @Mock
    private ProfileService profileService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private UserDetails userDetails;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private nevg.carpmap2.Repository.UserRepository users;

    @InjectMocks
    private ProfileController profileController;

    @Test
    void detailsGet_ShouldReturnProfileViewWithOverviewTab() {
        ProfileInfoDTO profileInfoDTO = profileInfo(1L);
        ProfileEditDTO profileEditDTO = new ProfileEditDTO();
        when(request.getRequestURI()).thenReturn("/profile/details");
        when(profileService.findProfile(userDetails)).thenReturn(profileInfoDTO);
        when(profileService.mapInfoDtoToEditDTO(profileInfoDTO)).thenReturn(profileEditDTO);

        ModelAndView result = profileController.details(null, userDetails);

        assertEquals("profile", result.getViewName());
        assertSame(profileInfoDTO, result.getModel().get("profileInfoDTO"));
        assertSame(profileEditDTO, result.getModel().get("profileEditDTO"));
        assertEquals("profile-overview", result.getModel().get("activeTab"));
        assertEquals("/profile/details", result.getModel().get("url"));
    }

    @Test
    void detailsPost_ShouldReturnEditTab_WhenBindingHasErrors() {
        ProfileEditDTO editDTO = new ProfileEditDTO();
        ProfileInfoDTO profileInfoDTO = profileInfo(1L);
        when(request.getRequestURI()).thenReturn("/profile/details/1");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(profileService.findProfileById(1L)).thenReturn(profileInfoDTO);

        ModelAndView result = profileController.details(1L, editDTO, bindingResult);

        assertEquals("profile", result.getViewName());
        assertSame(profileInfoDTO, result.getModel().get("profileInfoDTO"));
        assertEquals("profile-edit", result.getModel().get("activeTab"));
        verify(profileService, never()).editUser(editDTO);
    }

    @Test
    void detailsPost_ShouldEditUserAndReturnOverviewTab_WhenBindingHasNoErrors() {
        ProfileEditDTO editDTO = new ProfileEditDTO();
        editDTO.setId(1L);
        ProfileInfoDTO profileInfoDTO = profileInfo(1L);
        when(request.getRequestURI()).thenReturn("/profile/details/1");
        when(bindingResult.hasErrors()).thenReturn(false);
        when(profileService.findProfileById(1L)).thenReturn(profileInfoDTO);

        ModelAndView result = profileController.details(1L, editDTO, bindingResult);

        assertEquals("profile", result.getViewName());
        assertEquals("profile-overview", result.getModel().get("activeTab"));
        verify(profileService).editUser(editDTO);
    }

    @Test
    void newPassword_ShouldReturnChangePasswordTab_WhenBindingHasErrors() {
        ProfileNewPasswordDTO passwordDTO = new ProfileNewPasswordDTO();
        ProfileInfoDTO profileInfoDTO = profileInfo(1L);
        when(request.getRequestURI()).thenReturn("/profile/details/newPassword/1");
        when(profileService.findProfileById(1L)).thenReturn(profileInfoDTO);
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView result = profileController.newPassword(1L, passwordDTO, bindingResult);

        assertEquals("profile", result.getViewName());
        assertEquals("profile-change-password", result.getModel().get("activeTab"));
        verify(profileService, never()).changePassword(passwordDTO);
    }

    @Test
    void newPassword_ShouldRedirectDetails_WhenPasswordChangedSuccessfully() {
        ProfileNewPasswordDTO passwordDTO = new ProfileNewPasswordDTO();
        when(request.getRequestURI()).thenReturn("/profile/details/newPassword/1");
        when(profileService.findProfileById(1L)).thenReturn(profileInfo(1L));
        when(bindingResult.hasErrors()).thenReturn(false);
        when(profileService.changePassword(passwordDTO)).thenReturn(List.of());

        ModelAndView result = profileController.newPassword(1L, passwordDTO, bindingResult);

        assertEquals("redirect:/profile/details", result.getViewName());
    }

    @Test
    void newPassword_ShouldReturnErrors_WhenPasswordChangeFails() {
        ProfileNewPasswordDTO passwordDTO = new ProfileNewPasswordDTO();
        ErrorRegister error = new ErrorRegister();
        List<ErrorRegister> errors = List.of(error);
        when(request.getRequestURI()).thenReturn("/profile/details/newPassword/1");
        when(profileService.findProfileById(1L)).thenReturn(profileInfo(1L));
        when(bindingResult.hasErrors()).thenReturn(false);
        when(profileService.changePassword(passwordDTO)).thenReturn(errors);

        ModelAndView result = profileController.newPassword(1L, passwordDTO, bindingResult);

        assertEquals("profile", result.getViewName());
        assertEquals("profile-change-password", result.getModel().get("activeTab"));
        assertSame(errors, result.getModel().get("errors"));
    }

    @Test
    void modelAttributes_ShouldCreateEmptyDtos() {
        assertInstanceOf(ProfileNewPasswordDTO.class, profileController.profileNewPasswordDTO());
        assertInstanceOf(ProfileEditDTO.class, profileController.profileEditDTO());
    }

    private static ProfileInfoDTO profileInfo(Long id) {
        ProfileInfoDTO profileInfoDTO = new ProfileInfoDTO();
        profileInfoDTO.setId(id);
        return profileInfoDTO;
    }
}
