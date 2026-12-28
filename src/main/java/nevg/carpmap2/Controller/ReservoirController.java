package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Reservoirs.*;
import nevg.carpmap2.Models.Entity.Reservoir;
import nevg.carpmap2.Models.Enums.RoleType;
import nevg.carpmap2.Repository.ReservoirRepository;
import nevg.carpmap2.Service.CountryService;
import nevg.carpmap2.Service.FishService;
import nevg.carpmap2.Service.PictureService;
import nevg.carpmap2.Service.ReservoirsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UncheckedIOException;
import nevg.carpmap2.Models.Enums.ReservoirType;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.WebDataBinder;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/reservoirs/")
public class ReservoirController {

    private final ReservoirsService reservoirsService;
    private final FishService fishService;
    private final CountryService countryService;
    private final PictureService pictureService;
    private final ReservoirRepository reservoirRepository;

    public ReservoirController(ReservoirsService reservoirsService, FishService fishService,
                               CountryService countryService, PictureService pictureService,
                               ReservoirRepository reservoirRepository) {
        this.reservoirsService = reservoirsService;
        this.fishService = fishService;
        this.countryService = countryService;
        this.pictureService = pictureService;
        this.reservoirRepository = reservoirRepository;
    }

    @Transactional
    @DeleteMapping("delete/{id}")
    public ModelAndView delete(@PathVariable("id") Long id,
                               @AuthenticationPrincipal UserDetails userDetails) {
        if (checkForAdminRole(userDetails)) {
            reservoirsService.deleteReservoir(id);
        }
        return new ModelAndView("redirect:/reservoirs/reservoirsByType/reservoirs");
    }

    @GetMapping("reservoirsEdit/{id}")
    public ModelAndView reservoirsEdit(@PathVariable("id") Long id,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        boolean hasRoleAdmin = checkForAdminRole(userDetails);

        if (hasRoleAdmin) {
            ReservoirsEditDTO reservoirsEditDTO = reservoirsService.findReservoirToEdit(id);
            if (reservoirsEditDTO == null) {
                return new ModelAndView("errors/errorFindPage");
            }
            List<FishNameDTO> allFishName = fishService.getAllFishName();
            List<CountryDTO> allCountry = countryService.getAllCountry();

            ModelAndView modelAndView = new ModelAndView("reservoirEdit");
            modelAndView.addObject("reservoirsEditDTO", reservoirsEditDTO);
            modelAndView.addObject("fishTypeNonExist", allFishName);
            modelAndView.addObject("allCountry", allCountry);
            return modelAndView;
        }
        return new ModelAndView("index");
    }

    @InitBinder("reservoirsEditDTO")
    void editFields(WebDataBinder binder) {
        binder.setAllowedFields("name", "city", "country", "reservoirType", "latitude", "longitude",
                "iFrameMap", "phone", "facebookGroup", "elevationMeters", "information", "description",
                "fishName", "mainImage");
    }

    @PostMapping("reservoirsEdit/{id}")
    public ModelAndView reservoirsEdit(@PathVariable("id") Long id, @Valid ReservoirsEditDTO form,
                                       BindingResult errors, @AuthenticationPrincipal UserDetails userDetails,
                                       RedirectAttributes redirect) {
        if (!checkForAdminRole(userDetails)) return new ModelAndView("index");
        form.setId(id);
        if (!ReservoirsEditDTO.validLink(form.getiFrameMap())) {
            errors.rejectValue("iFrameMap", "invalid", "Въведете адрес за вграждане на карта.");
        }
        if (!ReservoirsEditDTO.validLink(form.getFacebookGroup())) {
            errors.rejectValue("facebookGroup", "invalid", "Въведете пълен адрес на групата.");
        }
        if (form.getReservoirType() == ReservoirType.ВСИЧКИ) {
            errors.rejectValue("reservoirType", "invalid", "Изберете тип водоем.");
        }
        if (!errors.hasErrors()) {
            try {
                String url = reservoirsService.editReservoir(form, userDetails);
                switch (url) {
                    case "" -> { return new ModelAndView("errors/errorFindPage"); }
                    case "existing name" -> errors.rejectValue("name", "duplicate", "Вече има водоем с това име или уеб адрес.");
                    case "invalid country" -> errors.rejectValue("country", "invalid", "Изберете държава от списъка.");
                    case "invalid fish" -> errors.rejectValue("fishName", "invalid", "Изберете риби от списъка.");
                    default -> {
                        redirect.addFlashAttribute("editNotice", "Промените са запазени успешно.");
                        return ReservoirRedirect.details(url, HttpStatus.SEE_OTHER);
                    }
                }
            } catch (IllegalArgumentException ex) {
                errors.rejectValue("mainImage", "invalid", "Изберете валидна снимка във формат JPG или PNG до 40 мегапиксела.");
            } catch (UncheckedIOException ex) {
                errors.rejectValue("mainImage", "upload", "Снимката не може да бъде прочетена или записана. Опитайте отново.");
            } catch (DataAccessException ex) {
                errors.reject("save", "Възникна грешка при записа. Опитайте отново.");
            }
        }

        ReservoirsEditDTO saved = reservoirsService.findReservoirToEdit(id);
        if (saved == null) return new ModelAndView("errors/errorFindPage");
        form.setMainUrlFromDisk(saved.getMainUrlFromDisk());
        form.setMainUrlImage(saved.getMainUrlImage());
        form.setUrlName(saved.getUrlName());
        return new ModelAndView("reservoirEdit")
                .addObject("fishTypeNonExist", fishService.getAllFishName())
                .addObject("allCountry", countryService.getAllCountry());
    }

    @GetMapping("gallery/{id}")
    public ModelAndView editGallery(@PathVariable("id") Long id,
                                    @AuthenticationPrincipal UserDetails userDetails) {

        boolean hasRoleAdmin = checkForAdminRole(userDetails);
        if (hasRoleAdmin) {
            List<ReservoirEditGalleryDTO> reservoirEditGalleryDTO = reservoirsService.getAllGalleryImage(id);
            int numberPictures = reservoirEditGalleryDTO.size();
            int remain = Math.max(0, 12 - numberPictures);
            ModelAndView modelAndView = new ModelAndView("reservoirEditGallery");
            modelAndView.addObject("idRes", id);
            reservoirRepository.findById(id).ifPresent(lake -> {
                modelAndView.addObject("lakeName", lake.getName());
                modelAndView.addObject("lakeUrl", lake.getUrlName());
            });
            modelAndView.addObject("uploadLimit", Math.min(4, remain));
            modelAndView.addObject("numberPictures", numberPictures);
            modelAndView.addObject("remain", remain);
            modelAndView.addObject("reservoirEditGalleryDTO", reservoirEditGalleryDTO);

            return modelAndView;
        }
        ModelAndView modelAndView = new ModelAndView("reservoirEditGallery");
        return modelAndView;
    }

    @PostMapping("gallery/upload-pictures/{id}")
    public ModelAndView uploadPicture(@PathVariable("id") Long id,
                                      @RequestParam(value = "pictures", required = false) List<MultipartFile> pictures,
                                      @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes redirectAttributes) {
        boolean hasRoleAdmin = checkForAdminRole(userDetails);
        if (pictures == null || pictures.isEmpty() || pictures.stream().allMatch(MultipartFile::isEmpty)){
            redirectAttributes.addFlashAttribute("fileNotFound", true);
            return new ModelAndView("redirect:/reservoirs/gallery/" + id);
        }
        if (hasRoleAdmin) {
            String result = pictureService.uploadImages(id, pictures);
            if ("pictures uploaded successfully".equals(result)) {
                redirectAttributes.addFlashAttribute("gallerySuccess", "Снимките са качени успешно.");
            } else {
                String message = switch (result) {
                    case "maximum 4 pictures allowed" -> "Можете да качите до 4 снимки наведнъж.";
                    case "gallery limit" -> "Избраните снимки надвишават свободните места в галерията.";
                    case "reservoir not exist" -> "Водоемът не е намерен.";
                    case "no pictures selected" -> "Изберете снимки за качване.";
                    case "invalid pictures" -> "Изберете непразни файлове с разширение.";
                    case "partial upload" -> "Качени са само част от снимките. Проверете галерията и изберете отново липсващите снимки.";
                    default -> "Качването не бе успешно. Изберете снимките отново и опитайте пак.";
                };
                redirectAttributes.addFlashAttribute("galleryError", message);
            }
        }

        return new ModelAndView("redirect:/reservoirs/gallery/" + id);
    }

    @PostMapping("gallery/edit/{id}")
    public ModelAndView reservoirsEdit(@PathVariable("id") Long id,
                                       @Valid EditGalleryDTO editGalleryDTO, BindingResult bindingResult,
                                       @AuthenticationPrincipal UserDetails userDetails) {

        ModelAndView modelAndView = new ModelAndView("redirect:/reservoirs/");
        return modelAndView;
    }

    @DeleteMapping("gallery/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ModelAndView deleteImage (@PathVariable("id") Long id,
                                     @RequestParam("idRes") Long idRes){

        String msg  = pictureService.deleteImage(id, idRes);
        if (msg.contains("Delete successful")){
            return new ModelAndView("redirect:/reservoirs/gallery/" + idRes);
        }
        return new ModelAndView("errors/errorFindPage404");
    }

    @ModelAttribute
    ReservoirsAddDTO reservoirsAddDTO() {
        return new ReservoirsAddDTO();
    }

    @ModelAttribute
    ReservoirEditGalleryDTO reservoirEditGalleryDTO() {
        return new ReservoirEditGalleryDTO();
    }

    @ModelAttribute
    ReservoirPostGalleryDTO reservoirPostGalleryDTO() {
        return new ReservoirPostGalleryDTO();
    }

    @ModelAttribute
    EditGalleryDTO galleryDTO() {
        return new EditGalleryDTO();
    }

    private static boolean checkForAdminRole(UserDetails userDetails) {
        String roleAdmin = "ROLE_" + RoleType.ADMIN;
        boolean hasRoleAdmin = userDetails.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(roleAdmin));
        return hasRoleAdmin;
    }
}
