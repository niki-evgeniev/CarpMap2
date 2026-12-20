package nevg.carpmap2.Controller;


import nevg.carpmap2.Models.DTO.ReservoirInfoDTO;
import nevg.carpmap2.Models.DTO.SearchDTO;
import nevg.carpmap2.Service.InformationService;
import nevg.carpmap2.Service.IpAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class InfoReservoirController {

    private final InformationService informationService;
    private final IpAddressService ipAddressService;

    public InfoReservoirController(InformationService informationService, IpAddressService ipAddressService) {
        this.informationService = informationService;
        this.ipAddressService = ipAddressService;
    }

    @GetMapping("/info")
    public ModelAndView getInfo(@PageableDefault(size = 10, sort = "totalVolume", direction = Sort.Direction.DESC) Pageable pageable,
                                HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        ipAddressService.checkIpAddressAndAddToDB(request.getRemoteAddr());
        Page<ReservoirInfoDTO> infoReservoirsDetails = informationService.getAllInformation(pageable);
        ModelAndView modelAndView = new ModelAndView("information");
        if (infoReservoirsDetails.isEmpty()) {
            System.err.println("API NOT RESPONDING");
        }else {
            System.out.println("API WORKING");
        }
        modelAndView.addObject("infoReservoirsDetails", infoReservoirsDetails);
        Sort.Order fillOrder = pageable.getSort().getOrderFor("fillPercentage");
        String infoSort = fillOrder == null ? "totalVolume,desc" :
                (fillOrder.isAscending() ? "fillPercentage,asc" : "fillPercentage,desc");
        modelAndView.addObject("infoSort", infoSort);
        modelAndView.addObject("currentUrl", requestURI);
        String navbarTransparent = "navbar";
        modelAndView.addObject("navbar", navbarTransparent);

        System.out.println("Information reservoir opening");
        return modelAndView;
    }

    @ModelAttribute
    SearchDTO searchDTO() {
        return new SearchDTO();
    }

}
