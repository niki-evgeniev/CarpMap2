package nevg.carpmap2.Utility;


import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirAllDTO;
import nevg.carpmap2.Service.ReservoirsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

@Component
public class GetReservoirView {

    private final ReservoirsService reservoirsService;

    public GetReservoirView(ReservoirsService reservoirsService) {
        this.reservoirsService = reservoirsService;
    }

    public ModelAndView getReservoirs(String type, Pageable pageable, HttpServletRequest request ) {
        ModelAndView modelAndView = new ModelAndView("reservoirs");
        var countries = reservoirsService.catalogCountries();
        String code = request.getParameter("country");
        code = code == null ? (countries.containsKey("BG") ? "BG" : "ALL") : code.strip().toUpperCase(java.util.Locale.ROOT);
        if (!"ALL".equals(code) && !countries.containsKey(code)) code = "ALL";
        String term = request.getParameter("reservoir");
        term = term == null ? "" : term.strip();
        Page<ReservoirAllDTO> allReservoirByType = countries.isEmpty() && term.isEmpty()
                ? reservoirsService.getReservoirsByType(type, pageable)
                : reservoirsService.catalog(type, "ALL".equals(code) ? null : code, term, pageable);
        modelAndView.addObject("countries", countries);
        modelAndView.addObject("countryCode", code);
        modelAndView.addObject("countryName", countries.getOrDefault(code, "Всички държави"));
        modelAndView.addObject("term", term);
        if (allReservoirByType == null) {
            return new ModelAndView("errors/errorFindPage404");
        }
        String requestURI = request.getRequestURI();
        if (requestURI.contains("/searchReservoir") || requestURI.contains("/search")) {
            requestURI = "/reservoirs/reservoirsByType";
        }
        modelAndView.addObject("allReservoir", allReservoirByType);
        modelAndView.addObject("type", type);
        modelAndView.addObject("currentUrl", requestURI);
        String navbarTransparent = "navbar";
        modelAndView.addObject("navbar", navbarTransparent);
        System.out.println("Reservoir type opening");
        return modelAndView;
    }
}
