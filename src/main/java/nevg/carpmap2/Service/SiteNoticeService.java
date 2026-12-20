package nevg.carpmap2.Service;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@Service
public class SiteNoticeService {
    private static final Pattern CONTACT = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|\\+359(?:[ -]?\\d){8,9}");
    private final JdbcTemplate jdbc;

    public SiteNoticeService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void initialize() {
        new ResourceDatabasePopulator(new ClassPathResource("site-notice-schema.sql"))
                .execute(Objects.requireNonNull(jdbc.getDataSource()));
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

        public List<Part> parts() {
            List<Part> parts = new ArrayList<>();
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
            return parts;
        }
    }

    public record Part(String text, String href) {}
}