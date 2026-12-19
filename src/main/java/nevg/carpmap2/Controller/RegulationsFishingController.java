package nevg.carpmap2.Controller;


import nevg.carpmap2.Service.IpAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import reactor.netty.http.server.HttpServerRequest;

@Controller
@RequestMapping("/fishing/")
public class RegulationsFishingController {
    private final IpAddressService ipAddressService;

    public RegulationsFishingController(IpAddressService ipAddressService) {
        this.ipAddressService = ipAddressService;
    }

    @GetMapping("noshten-ribolov-2026")
    public ModelAndView nightFishing (HttpServletRequest request){
        ipAddressService.checkIpAddressAndAddToDB(request.getRemoteAddr());
        request.getSession(true);
        String navbarTransparent = "navbar";
        ModelAndView modelAndView = new ModelAndView("regulations/nightFishing");
        modelAndView.addObject("navbar", navbarTransparent);
        modelAndView.addObject("currentUrl", request.getRequestURI());
        return modelAndView;
    }

    @GetMapping("zabrana-za-ribolov-2026")
    public ModelAndView banFishing (HttpServletRequest request){
        ipAddressService.checkIpAddressAndAddToDB(request.getRemoteAddr());
        request.getSession(true);
        String navbarTransparent = "navbar";
        ModelAndView modelAndView = new ModelAndView("regulations/banFishing2026");
        modelAndView.addObject("navbar", navbarTransparent);
        modelAndView.addObject("currentUrl", request.getRequestURI());
        return modelAndView;
    }
}
