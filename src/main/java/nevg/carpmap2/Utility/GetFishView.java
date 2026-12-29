package nevg.carpmap2.Utility;

import nevg.carpmap2.Models.DTO.Fish.FishListAllDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

@Component
public class GetFishView {

    private static String order(HttpServletRequest request) {
        String value = request.getParameter("order");
        return "popular".equals(value) || "newest".equals(value) ? value : "all";
    }

    public static Pageable ordered(Pageable page, HttpServletRequest request) {
        if (page.isUnpaged()) return page;
        Sort byName = Sort.by("name", "id");
        Sort sort = switch (order(request)) {
            case "popular" -> Sort.by("countVisitors").descending().and(byName);
            case "newest" -> Sort.by("addedOnDate").descending().and(byName);
            default -> byName;
        };
        return PageRequest.of(page.getPageNumber(), page.getPageSize(), sort);
    }

    public ModelAndView getFish(Pageable pageable, HttpServletRequest request, Page<FishListAllDTO> getAllFishList) {
        ModelAndView modelAndView = new ModelAndView("fish");
        String requestURI = request.getRequestURI();
        if (requestURI.contains("/searchFishName") || requestURI.contains("/search")) {
            requestURI = "/fish-list-type";
        }
        String query = request.getParameter("name");
        if (query == null) query = request.getParameter("reservoir");
        boolean searching = query != null && !query.isBlank();
        modelAndView.addObject("fishOrder", order(request));
        modelAndView.addObject("fishQuery", searching ? query.strip() : null);
        modelAndView.addObject("fishPath", searching ? "/searchFishName" : "/fish-list-type/fishing-type");
        modelAndView.addObject("currentUrl", requestURI);
        modelAndView.addObject("allFishList", getAllFishList);
        String navbarTransparent = "navbar";
        modelAndView.addObject("navbar", navbarTransparent);
        System.out.println("fishList type opening");
        return modelAndView;
    }
}
