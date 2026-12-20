package nevg.carpmap2.Service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import org.w3c.dom.Element;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

@Service
public class LinkStatisticsService {
    private final JdbcTemplate jdbc;

    public LinkStatisticsService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public LocalDate today() {
        return LocalDate.now(ZoneId.of("Europe/Sofia"));
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() throws Exception {
        new ResourceDatabasePopulator(new ClassPathResource("link-statistics-schema.sql"))
                .execute(Objects.requireNonNull(jdbc.getDataSource()));
        synchronizeSitemap();
    }

    public void synchronizeSitemap() throws Exception {
        Path sitemap = Path.of("sitemap", "sitemap.xml");
        if (!Files.isRegularFile(sitemap)) return;
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        try (var stream = Files.newInputStream(sitemap)) {
            var locations = factory.newDocumentBuilder().parse(stream).getElementsByTagNameNS("*", "loc");
            for (int i = 0; i < locations.getLength(); i++) {
                String url = ((Element) locations.item(i)).getTextContent().trim();
                String path = normalize(URI.create(url).getRawPath());
                jdbc.update("INSERT INTO links (url, path) VALUES (?, ?) ON DUPLICATE KEY UPDATE url = VALUES(url)", url, path);
            }
        }
    }

    public void record(String path) {
        jdbc.update("""
                INSERT INTO link_daily_visits (link_id, visit_date, visits)
                SELECT id, ?, 1 FROM links WHERE path = ?
                ON DUPLICATE KEY UPDATE visits = visits + 1
                """, today(), normalize(path));
    }

    private String normalize(String path) {
        return path.length() > 1 && path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
    }

    public List<Row> report(LocalDate from, LocalDate to, String sort) {
        String order = switch (sort) {
            case "total" -> "total_views DESC, l.path";
            case "path" -> "l.path";
            default -> "period_views DESC, l.path";
        };
        return jdbc.query("""
                SELECT l.url, l.path,
                    COALESCE(SUM(CASE WHEN d.visit_date BETWEEN ? AND ? THEN d.visits ELSE 0 END), 0) AS period_views,
                    COALESCE(SUM(d.visits), 0) AS total_views
                FROM links l LEFT JOIN link_daily_visits d ON d.link_id = l.id
                GROUP BY l.id, l.url, l.path ORDER BY
                """ + order, (rs, rowNum) -> new Row(rs.getString("path"), rs.getLong("period_views"), rs.getLong("total_views")), from, to);
    }

    public record Row(String path, long periodViews, long totalViews) {}
}