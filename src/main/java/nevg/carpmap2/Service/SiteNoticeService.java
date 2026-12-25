package nevg.carpmap2.Service;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@Service
public class SiteNoticeService {
    private static final Pattern CONTACT = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|\\+359(?:[ -]?\\d){8,9}");
    private static final Pattern LINK = Pattern.compile(
            "<a\\s+href\\s*=\\s*([\"'])([^\"'<>\\s]+)\\1\\s*>([^<>]+)</a>", Pattern.CASE_INSENSITIVE);
    private final JdbcTemplate jdbc;

    public SiteNoticeService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void initialize() {
        new ResourceDatabasePopulator(new ClassPathResource("site-notice-schema.sql"))
                .execute(Objects.requireNonNull(jdbc.getDataSource()));
        int capacity = jdbc.query("SELECT title FROM carpmap2_site_notice WHERE 1=0",
                rs -> { return rs.getMetaData().getPrecision(1); });
        if (capacity < 500) {
            jdbc.execute("ALTER TABLE carpmap2_site_notice MODIFY COLUMN title VARCHAR(500) NOT NULL");
        }
        try {
            jdbc.update("INSERT INTO carpmap2_site_notice (id, title, explanation, enabled) VALUES (1, '', '', FALSE)");
        } catch (DuplicateKeyException ignored) {
            // Preserve the saved message on subsequent starts.
        }
    }

    public Notice current() {
        return jdbc.queryForObject("SELECT title, explanation, enabled FROM carpmap2_site_notice WHERE id = 1",
                (rs, row) -> new Notice(rs.getString("title"), rs.getString("explanation"), rs.getBoolean("enabled")));
    }

    public void save(String title, String explanation, boolean enabled) {
        jdbc.update("UPDATE carpmap2_site_notice SET title = ?, explanation = ?, enabled = ? WHERE id = 1",
                title.strip(), explanation.strip(), enabled);
    }

    public record Notice(String title, String explanation, boolean enabled) {
        public boolean visible() {
            return enabled && (!title.isBlank() || !explanation.isBlank());
        }

        public List<Part> titleParts() {
            return parse(title);
        }

        public List<Part> parts() {
            return parse(explanation);
        }

        private static List<Part> parse(String text) {
            List<Part> parts = new ArrayList<>();
            var link = LINK.matcher(text);
            int start = 0;
            while (link.find()) {
                addContacts(parts, text.substring(start, link.start()));
                String href = link.group(2).replace("&amp;", "&");
                parts.add(new Part(link.group(3), allowed(href) ? href : null));
                start = link.end();
            }
            addContacts(parts, text.substring(start));
            return parts;
        }

        private static boolean allowed(String href) {
            try {
                URI uri = URI.create(href);
                if (href.startsWith("/")) return !href.startsWith("//");
                return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                        && uri.getRawUserInfo() == null;
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }

        private static void addContacts(List<Part> parts, String explanation) {
            var matcher = CONTACT.matcher(explanation);
            int start = 0;
            while (matcher.find()) {
                if (start < matcher.start()) parts.add(new Part(explanation.substring(start, matcher.start()), null));
                String contact = matcher.group();
                String href = contact.startsWith("+359") ? "tel:" + contact.replaceAll("[ -]", "") : "mailto:" + contact;
                parts.add(new Part(contact, href));
                start = matcher.end();
            }
            if (start < explanation.length()) parts.add(new Part(explanation.substring(start), null));
        }
    }

    public record Part(String text, String href) {}
}