package nevg.carpmap2.Controller;

import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.ProfilePreferences;
import nevg.carpmap2.Utility.ProfileLinks;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.function.Consumer;
import nevg.carpmap2.Models.DTO.Profile.ProfileEditDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileInfoDTO;
import nevg.carpmap2.Models.DTO.Profile.ProfileNewPasswordDTO;
import nevg.carpmap2.Models.DTO.Users.ErrorRegister;
import nevg.carpmap2.Service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/profile/")
public class ProfileController {

    private final String OVERVIEW = "profile-overview";
    private final String EDIT = "profile-edit";
    private final String SETTINGS = "profile-settings";
    private final String CHANGE_PASSWORD = "profile-change-password";
    private final UserRepository users;
    private final ProfilePreferences preferences;
    private final ProfileService profileService;
    private final HttpServletRequest request;

    public ProfileController(ProfileService profileService, HttpServletRequest request,
                             UserRepository users, ProfilePreferences preferences) {
        this.users = users;
        this.preferences = preferences;
        this.profileService = profileService;
        this.request = request;
    }

    @GetMapping("details")
    public ModelAndView details(@RequestParam(value = "activeTab", required = false) String activeTab,
                                @AuthenticationPrincipal UserDetails userDetails) {
//        PROFILE USER
        String url = request.getRequestURI();
        ModelAndView modelAndView = getAllView(userDetails);
        modelAndView.addObject("url", url);
        boolean settings = SETTINGS.equals(activeTab) && request.isUserInRole("ADMIN");
        modelAndView.addObject("activeTab", settings ? SETTINGS :
                EDIT.equals(activeTab) || CHANGE_PASSWORD.equals(activeTab) ? activeTab : OVERVIEW);
        return modelAndView;
    }

    @PostMapping("settings/{id}")
    @PreAuthorize("hasRole('ADMIN') and @userRepository.existsByIdAndUsername(#id, authentication.name)")
    public String settings(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean changesMade,
                           @RequestParam(defaultValue = "false") boolean newProducts,
                           @RequestParam(defaultValue = "false") boolean proOffers,
                           org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {
        preferences.saveNotifications(id, changesMade, newProducts, proOffers);
        flash.addFlashAttribute("profileNotice", "Предпочитанията са запазени.");
        return "redirect:/profile/details?activeTab=profile-settings";
    }

    @PostMapping("details/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userRepository.existsByIdAndUsername(#id, authentication.name)")
    public ModelAndView details(@PathVariable("id") Long id,
                                @Valid ProfileEditDTO profileEditDTO,
                                BindingResult bindingResult) {
        ModelAndView modelAndView = new ModelAndView("profile");
        String url = request.getRequestURI();
        modelAndView.addObject("url", url);
        profileEditDTO.setId(id);
        if (!bindingResult.hasErrors()) {
            if (users.existsByEmailIgnoreCaseAndIdNot(profileEditDTO.getEmail(), id)) {
                bindingResult.rejectValue("email", "duplicate", "Този имейл вече се използва.");
            }
            link("facebook", profileEditDTO.getFacebook(), "facebook.com", profileEditDTO::setFacebook, bindingResult);
            link("instagram", profileEditDTO.getInstagram(), "instagram.com", profileEditDTO::setInstagram, bindingResult);
            link("twitter", profileEditDTO.getTwitter(), "twitter.com", profileEditDTO::setTwitter, bindingResult);
            link("linkedIn", profileEditDTO.getLinkedIn(), "linkedin.com", profileEditDTO::setLinkedIn, bindingResult);
        }
        if (bindingResult.hasErrors()) {
            modelAndView.addObject("profileInfoDTO", profileService.findProfileById(id));
            modelAndView.addObject("activeTab", EDIT);
            return modelAndView;
        }
        profileService.editUser(profileEditDTO);
        modelAndView.addObject("profileNotice", "Профилът е запазен.");
        getEditDTOAndNewPasswordDTO(modelAndView, profileService.findProfileById(id), profileEditDTO.getId());
        modelAndView.addObject("activeTab", OVERVIEW);
        return modelAndView;
    }

    private void link(String field, String value, String domain, Consumer<String> setter, BindingResult errors) {
        String normalized = ProfileLinks.normalize(value, domain);
        if (value != null && !value.isBlank() && (normalized == null || normalized.length() > 200)) {
            errors.rejectValue(field, "invalid", "Въведете потребителско име или адрес от " + domain + ".");
        } else {
            setter.accept(normalized);
        }
    }

    @PostMapping("details/newPassword/{id}")
    @PreAuthorize("@userRepository.existsByIdAndUsername(#id, authentication.name)")
    public ModelAndView newPassword(@PathVariable("id") Long id,
                                    @Valid ProfileNewPasswordDTO profileNewPasswordDTO,
                                    BindingResult bindingResult) {
        ModelAndView modelAndView = new ModelAndView("profile");
        String url = request.getRequestURI();
        modelAndView.addObject("url", url);
        profileNewPasswordDTO.setId(id);
        var profile = profileService.findProfileById(id);
        modelAndView.addObject("profileInfoDTO", profile);
        modelAndView.addObject("profileEditDTO", profileService.mapInfoDtoToEditDTO(profile));

        if (bindingResult.hasErrors()) {
            modelAndView.addObject("activeTab", CHANGE_PASSWORD);
            return modelAndView;
        }

        List<ErrorRegister> err = profileService.changePassword(profileNewPasswordDTO);

        if (err.isEmpty()) {
            var flash = org.springframework.web.servlet.support.RequestContextUtils.getOutputFlashMap(request);
            if (flash != null) flash.put("profileNotice", "Паролата е променена.");
            return new ModelAndView("redirect:/profile/details");
        }
        modelAndView.addObject("activeTab", CHANGE_PASSWORD);
        modelAndView.addObject("errors", err);

        return modelAndView;
    }

    @ModelAttribute
    ProfileNewPasswordDTO profileNewPasswordDTO() {
        return new ProfileNewPasswordDTO();
    }

    @ModelAttribute
    ProfileEditDTO profileEditDTO() {
        return new ProfileEditDTO();
    }


    private ModelAndView getAllView(UserDetails userDetails) {
        ModelAndView modelAndView = new ModelAndView("profile");
        ProfileInfoDTO profileInfoDTO = profileService.findProfile(userDetails);
        getEditDTOAndNewPasswordDTO(modelAndView, profileInfoDTO, profileInfoDTO.getId());
        ProfileEditDTO map = profileService.mapInfoDtoToEditDTO(profileInfoDTO);
        modelAndView.addObject("profileEditDTO", map);
        return modelAndView;
    }

    private void getEditDTOAndNewPasswordDTO(ModelAndView modelAndView, ProfileInfoDTO profileService,
                                             Long profileEditDTO) {
        modelAndView.addObject("profileInfoDTO", profileService);
        ProfileNewPasswordDTO profileNewPasswordDTO = new ProfileNewPasswordDTO();
        profileNewPasswordDTO.setId(profileEditDTO);
        modelAndView.addObject("profileNewPasswordDTO", profileNewPasswordDTO);
    }

}
