package nevg.carpmap2.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nevg.carpmap2.Service.SeoService;
import nevg.carpmap2.Service.PageSeoCatalog;
import nevg.carpmap2.Models.DTO.Reservoirs.ReservoirsDetailsDTO;
import nevg.carpmap2.Models.DTO.Fish.FishDetailsDTO;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class SeoInterceptor implements HandlerInterceptor {
    private final SeoService seo;
    public SeoInterceptor(SeoService seo) { this.seo = seo; }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView view) {
        if (view == null || view.getViewName() == null) return;
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("reservoirsDetailsNew".equals(view.getViewName())) {
            view.addObject("pageSeo", seo.get(SeoService.Kind.RESERVOIR, ((ReservoirsDetailsDTO) view.getModel().get("details")).getUrlName()));
        } else if ("fishDetails".equals(view.getViewName())) {
            view.addObject("pageSeo", seo.get(SeoService.Kind.FISH, ((FishDetailsDTO) view.getModel().get("fishDetailsDTO")).getUrlName()));
        } else if ("POST".equals(request.getMethod()) && view.getViewName().startsWith("redirect:")
                && (path.equals("/reservoirs/add/reservoirAdd") || path.equals("/fish-list-type/add/adding-fish"))) {
            seo.synchronize();
        } else {
            PageSeoCatalog.byPath(path, view.getViewName()).ifPresent(page -> {
                var metadata = seo.get(SeoService.Kind.PAGE, page.slug());
                String canonical = "https://carpmap.bg" + page.path();
                if ("reservoirs".equals(view.getViewName()) && view.getModel().get("countryCode") instanceof String code
                        && !"BG".equals(code)) {
                    String heading = switch (String.valueOf(view.getModel().get("type"))) {
                        case "private_reservoir" -> "Частни язовири";
                        case "free_reservoir" -> "Държавни язовири";
                        case "countVisitors" -> "Най-посещавани язовири";
                        default -> "Язовири и водоеми";
                    };
                    String label = heading + " · " + view.getModel().get("countryName");
                    canonical += "?country=" + code;
                    if (metadata != null) metadata = new SeoService.Seo(label + " | CarpMap.bg",
                            label + ". Снимки, видове риба и места за риболов.", "язовири, риболов",
                            metadata.imageUrl(), false, metadata.updatedAt());
                }
                view.addObject("pageSeo", metadata);
                view.addObject("seoCanonical", canonical);
            });
        }
    }
}