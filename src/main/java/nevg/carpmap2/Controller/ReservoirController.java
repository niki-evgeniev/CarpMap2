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

import java.io.UnsupportedEncodingException;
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

    @PostMapping("reservoirsEdit/{id}")
    public ModelAndView reservoirsEdit(@Valid ReservoirsEditDTO reservoirsEditDTO, BindingResult bindingResult,
                                       @AuthenticationPrincipal UserDetails userDetails) throws UnsupportedEncodingException {
        boolean nameExisting = false;

        if (!bindingResult.hasErrors()) {
            String urlName = reservoirsService.editReservoir(reservoirsEditDTO, userDetails);
            if (urlName.isEmpty()) {
                return new ModelAndView("errors/errorFindPage");
            } else if (urlName.equals("existing name")) {
                nameExisting = true;
            } else {
                String name = reservoirsEditDTO.getName();
                return new ModelAndView("redirect:/reservoirs/" + urlName);
            }

        }
        List<FishNameDTO> allFishName = fishService.getAllFishName();
        List<CountryDTO> allCountry = countryService.getAllCountry();
        ModelAndView modelAndView = new ModelAndView("reservoirEdit");
        modelAndView.addObject("fishTypeNonExist", allFishName);
        modelAndView.addObject("nameExisting", nameExisting);
        modelAndView.addObject("allCountry", allCountry);

        return modelAndView;
    }

    @GetMapping("gallery/{id}")
    public ModelAndView editGallery(@PathVariable("id") Long id,
                                    @AuthenticationPrincipal UserDetails userDetails) {

        boolean hasRoleAdmin = checkForAdminRole(userDetails);
        if (hasRoleAdmin) {
            List<ReservoirEditGalleryDTO> reservoirEditGalleryDTO = reservoirsService.getAllGalleryImage(id);
            int numberPictures = reservoirEditGalleryDTO.size();
            int remain = 12 - numberPictures;
            ModelAndView modelAndView = new ModelAndView("reservoirEditGallery");
            modelAndView.addObject("idRes", id);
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
                                      @RequestParam("pictures") List<MultipartFile> pictures,
                                      @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes redirectAttributes) {
        boolean hasRoleAdmin = checkForAdminRole(userDetails);
        if (pictures == null || pictures.isEmpty() || pictures.stream().allMatch(MultipartFile::isEmpty)){
            redirectAttributes.addFlashAttribute("fileNotFound", true);
            System.out.println("/reservoirs/gallery/" + id);
            return new ModelAndView("redirect:/reservoirs/gallery/" + id);
        }
        if (hasRoleAdmin) {
            String msg = pictureService.uploadImages(id, pictures);
            System.out.println(msg);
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
