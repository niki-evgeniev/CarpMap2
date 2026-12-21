package nevg.carpmap2.Controller;

import nevg.carpmap2.Service.SeoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/settings/seo")
public class SeoController {
    private final SeoService service;
    public SeoController(SeoService service) { this.service = service; }

    @GetMapping
    public String list(Model model) {
        var entries = service.all();
        var titles = entries.stream().filter(e -> !e.seo().title().isBlank()).collect(Collectors.groupingBy(e -> e.seo().title().strip().toLowerCase(java.util.Locale.ROOT), Collectors.counting()));
        var descriptions = entries.stream().filter(e -> !e.seo().description().isBlank()).collect(Collectors.groupingBy(e -> e.seo().description().strip().toLowerCase(java.util.Locale.ROOT), Collectors.counting()));
        model.addAllAttributes(Map.of("entries", entries, "titles", titles, "descriptions", descriptions));
        return "admin-seo";
    }

    @GetMapping("/{kind}/{slug}")
    public String edit(@PathVariable String kind, @PathVariable String slug, Model model) {
        var type = SeoService.Kind.parse(kind);
        return editor(kind, slug, service.get(type, slug), model);
    }

    @PostMapping("/{kind}/{slug}")
    public String save(@PathVariable String kind, @PathVariable String slug,
                       @RequestParam(defaultValue = "") String title, @RequestParam(defaultValue = "") String description,
                       @RequestParam(defaultValue = "") String keywords, @RequestParam(defaultValue = "") String imageUrl,
                       @RequestParam(defaultValue = "save") String action, Model model, RedirectAttributes redirect) {
        var type = SeoService.Kind.parse(kind);
        if ("reset".equals(action)) {
            service.reset(type, slug);
        } else {
            var seo = new SeoService.Seo(title.strip(), description.strip(), keywords.strip(), imageUrl.strip(), true, null);
            if (seo.title().isBlank() || seo.description().isBlank() || seo.title().length() > 255 || seo.description().length() > 500
                    || seo.keywords().length() > 1000 || seo.imageUrl().length() > 2048 || !validImage(seo.imageUrl())) {
                model.addAttribute("seoError", "Въведете заглавие, описание и валиден HTTP(S) адрес на изображението. Проверете дължините на полетата.");
                return editor(kind, slug, seo, model);
            }
            service.save(type, slug, seo, true);
        }
        redirect.addFlashAttribute("seoSaved", true);
        return "redirect:/admin/settings/seo/{kind}/{slug}";
    }

    private boolean validImage(String image) {
        if (image.isBlank()) return true;
        try {
            URI uri = URI.create(image);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (IllegalArgumentException ex) { return false; }
    }

    private String editor(String kind, String slug, SeoService.Seo seo, Model model) {
        var type = SeoService.Kind.parse(kind);
        model.addAllAttributes(Map.of("kind", kind, "slug", slug, "seo", seo, "entityName", service.name(type, slug), "publicPath", service.path(type, slug)));
        return "seo-edit";
    }
}