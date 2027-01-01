package nevg.carpmap2.Service;

import nevg.carpmap2.Repository.CountryRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LlmsService {
    private final CountryRepository countries;
    private final String template;
    private volatile String document;

    public LlmsService(CountryRepository countries) throws IOException {
        this.countries = countries;
        template = new ClassPathResource("llms-template.md").getContentAsString(StandardCharsets.UTF_8);
    }

    public String document() {
        return document;
    }

    public void refresh(List<PublicPageCatalog.Page> pages) {
        Set<String> details = pages.stream().map(PublicPageCatalog.Page::path)
                .filter(PublicPageCatalog::isDetail)
                .filter(path -> !path.equals("/fish-list-type/fishing-type"))
                .collect(Collectors.toSet());
        long reservoirs = details.stream().filter(path -> path.startsWith("/reservoirs/")).count();
        long fish = details.stream().filter(path -> path.startsWith("/fish-list-type/")).count();
        StringBuilder links = new StringBuilder();
        for (var country : countries.withReservoirs()) {
            String code = country.getCountryCode().strip().toUpperCase(Locale.ROOT);
            if (!code.matches("[A-Z]{2}")) continue;
            String name = country.getCountry().replaceAll("[\\p{Cntrl}\\[\\]]", " ").strip();
            links.append("- [").append(name).append("](").append(PublicPageCatalog.ORIGIN)
                    .append("/reservoirs/reservoirsByType/reservoirs?country=").append(code).append(")\n");
        }
        document = template.lines()
                .filter(line -> availableExample(line, details))
                .collect(Collectors.joining("\n", "", "\n"))
                .replace("{{reservoirs}}", reservoirs == 1 ? "1 водоем" : reservoirs + " водоема")
                .replace("{{fish}}", fish == 1 ? "1 вид риба" : fish + " вида риби")
                .replace("{{countries}}", links.toString().stripTrailing());
    }

    private static boolean availableExample(String line, Set<String> details) {
        String marker = "](" + PublicPageCatalog.ORIGIN;
        int start = line.indexOf(marker);
        if (start < 0) return true;
        String path = line.substring(start + marker.length()).split("[?)]", 2)[0];
        return !PublicPageCatalog.isDetail(path) || path.equals("/fish-list-type/fishing-type")
                || details.contains(path);
    }
}
