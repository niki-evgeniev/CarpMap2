package nevg.carpmap2.Service;

import nevg.carpmap2.Models.Enums.ReservoirType;
import nevg.carpmap2.Repository.FishListRepository;
import nevg.carpmap2.Repository.ReservoirRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;

@Service
public class PublicPageCatalog {
    public static final String ORIGIN = "https://carpmap.bg";
    private static final String RESERVOIRS = "/reservoirs/";
    private static final String FISH = "/fish-list-type/";
    private final ReservoirRepository reservoirs;
    private final FishListRepository fish;
    private final LinkStatisticsService statistics;

    public PublicPageCatalog(ReservoirRepository reservoirs, FishListRepository fish, LinkStatisticsService statistics) {
        this.reservoirs = reservoirs;
        this.fish = fish;
        this.statistics = statistics;
    }

    public static String reservoirPath(String slug) { return RESERVOIRS + slug; }
    public static String fishPath(String slug) { return FISH + slug; }

    static boolean isDetail(String path) {
        return (path.startsWith(RESERVOIRS) || path.startsWith(FISH))
                && path.lastIndexOf('/') == path.indexOf('/', 1);
    }

    public record Page(String path, LocalDate modified, boolean monthly, double priority) {}

    @Transactional
    public List<Page> synchronize() {
        var known = statistics.activePaths();
        var pages = new LinkedHashMap<String, Page>();
        LocalDate today = statistics.today();
        for (var entry : PageSeoCatalog.PAGES) {
            String path = entry.path();
            Page page = switch (entry.slug()) {
                case "night-fishing", "fishing-ban" -> new Page(path, LocalDate.of(2026, 5, 1), true, 0.9);
                case "cookie-policy", "privacy-policy", "site-map", "terms-and-conditions" ->
                        new Page(path, LocalDate.of(2026, 5, 1), true, 0.8);
                case "announced", "blog", "about", "contact" -> new Page(path, LocalDate.of(2026, 5, 25), false, 1);
                case "reservoirs-popular", "reservoirs-private", "reservoirs-free" -> new Page(path, today, false, 0.8);
                default -> new Page(path, today, false, 1);
            };
            pages.put(path, page);
        }
        for (var lake : reservoirs.findAllProjectedBy()) {
            String slug = lake.getUrlName();
            if (slug == null || slug.isBlank()) continue;
            LocalDateTime date = lake.getModifiedDate() != null ? lake.getModifiedDate() : lake.getCreateDate();
            LocalDate modified = lake.getReservoirType() == ReservoirType.ЧАСТЕН && date != null ? date.toLocalDate() : today;
            String path = reservoirPath(slug);
            pages.put(path, new Page(path, modified, false, 1));
        }
        for (var species : fish.findAllProjectedBy()) {
            String slug = species.getUrlName();
            if (slug == null || slug.isBlank()) continue;
            String path = fishPath(slug);
            LocalDateTime date = species.getAddedOnDate();
            pages.put(path, new Page(path, date == null ? today : date.toLocalDate(), false, 1));
        }
        statistics.synchronize(known, pages.keySet());
        return List.copyOf(pages.values());
    }
}
