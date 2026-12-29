package nevg.carpmap2.Controller;


import nevg.carpmap2.Models.DTO.Fish.AddFishDTO;
import nevg.carpmap2.Models.DTO.Fish.FishDetailsDTO;
import nevg.carpmap2.Models.DTO.Fish.FishListAllDTO;
import nevg.carpmap2.Models.DTO.Fish.SearchFishDTO;
import nevg.carpmap2.Service.FishListService;
import nevg.carpmap2.Service.IpAddressService;
import nevg.carpmap2.Utility.GetFishView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;


@Controller
@RequestMapping("/fish-list-type/")
public class FishController {

    private final FishListService fishListService;
    private final GetFishView getFishView;
    private final IpAddressService ipAddressService;

    public FishController(FishListService fishListService, GetFishView getFishView,
                          IpAddressService ipAddressService) {
        this.fishListService = fishListService;
        this.getFishView = getFishView;
        this.ipAddressService = ipAddressService;
    }


    @GetMapping("fishing-type")
    public ModelAndView getFish(@PageableDefault(size = 12, sort = "name") Pageable pageable,
                                HttpServletRequest request) {
        ipAddressService.checkIpAddressAndAddToDB(request.getRemoteAddr());
        pageable = GetFishView.ordered(pageable, request);
        Page<FishListAllDTO> getAllFishList = fishListService.getAll(pageable);
        return getFishView.getFish(pageable, request,getAllFishList);
    }

    @GetMapping("add/adding-fish")
    public ModelAndView addFish() {
        ModelAndView modelAndView = new ModelAndView("fishAdd");
        return modelAndView;
    }

    @PostMapping("add/adding-fish")
    public ModelAndView addFish(@Valid AddFishDTO addFishDTO,
                                BindingResult bindingResult,
                                @AuthenticationPrincipal UserDetails userDetails) {

        boolean checkNameIsExist = fishListService.checkName(addFishDTO.getName());

        ModelAndView modelAndView = new ModelAndView("fishAdd");
        if (checkNameIsExist) {
            modelAndView.addObject("existingName", true);
        } else if (!bindingResult.hasErrors()) {
            fishListService.addFishList(addFishDTO, userDetails);
            return new ModelAndView("redirect:/fish-list-type/fishing-type");
        }
        return modelAndView;
    }

    @GetMapping("{urlName}")
    public ModelAndView getFishInformation(@PathVariable("urlName") String urlName,
                                           HttpServletRequest request) {
        ipAddressService.checkIpAddressAndAddToDB(request.getRemoteAddr());
        FishDetailsDTO fishDetailsDTO = fishListService.getFishListDetails(urlName);
        if(fishDetailsDTO == null){
            return new ModelAndView(
                    "redirect:/fish-list-type/fishing-type");
        }
        ModelAndView modelAndView = new ModelAndView("fishDetails");
        modelAndView.addObject("fishDetailsDTO", fishDetailsDTO);
        modelAndView.addObject("currentUrl", request.getRequestURI());
        return modelAndView;
    }

    @Transactional
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("delete/{urlName}")
    public ModelAndView deleteFishListDetails(@PathVariable String urlName) {

        fishListService.deleteFishListDetails(urlName);

        System.out.println("DELETE " + urlName);
        return new ModelAndView("redirect:/fish-list-type/fishing-type");
    }

    @ModelAttribute
    AddFishDTO addFishDTO() {
        return new AddFishDTO();
    }

    @ModelAttribute
    SearchFishDTO searchFishDTO(){
        return new SearchFishDTO();
    }
}
