package nevg.carpmap2.Service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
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

    public void initialize() {
        new ResourceDatabasePopulator(new ClassPathResource("link-statistics-schema.sql"))
                .execute(Objects.requireNonNull(jdbc.getDataSource()));
        // CREATE TABLE IF NOT EXISTS leaves installations with the original schema unchanged.
        boolean hasActive = jdbc.query("SELECT * FROM links WHERE 1=0", (ResultSetExtractor<Boolean>) rs -> {
            var columns = rs.getMetaData();
            for (int i = 1; i <= columns.getColumnCount(); i++) {
                if ("active".equalsIgnoreCase(columns.getColumnName(i))) return true;
            }
            return false;
        });
        if (!hasActive) jdbc.execute("ALTER TABLE links ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE");
    }

    private static final String UPSERT = """
            INSERT INTO links (url, path, active) VALUES (?, ?, TRUE)
            ON DUPLICATE KEY UPDATE url = VALUES(url), active = TRUE
            """;

    public void register(String path) {
        jdbc.update(UPSERT, PublicPageCatalog.ORIGIN + path, path);
    }

    public void deactivate(String path) {
        jdbc.update("UPDATE links SET active = FALSE WHERE path = ?", path);
    }

    @Transactional
    public void rename(String from, String to) {
        if (from.equals(to)) {
            register(to);
            return;
        }
        var target = jdbc.queryForList("SELECT id FROM links WHERE path = ? FOR UPDATE", Long.class, to);
        if (target.isEmpty()) {
            if (jdbc.update("UPDATE links SET path = ?, url = ?, active = TRUE WHERE path = ?",
                    to, PublicPageCatalog.ORIGIN + to, from) == 0) register(to);
            return;
        }
        // A previously used destination may already have visits on the same dates.
        register(to);
        long id = target.getFirst();
        var source = jdbc.queryForList("SELECT id FROM links WHERE path = ? FOR UPDATE", Long.class, from);
        if (source.isEmpty() || source.getFirst() == id) return;
        long oldId = source.getFirst();
        jdbc.update("""
                INSERT INTO link_daily_visits (link_id, visit_date, visits)
                SELECT ?, v.visit_date, v.visits FROM link_daily_visits v WHERE v.link_id = ?
                ON DUPLICATE KEY UPDATE visits = link_daily_visits.visits + VALUES(visits)
                """, id, oldId);
        jdbc.update("DELETE FROM link_daily_visits WHERE link_id = ?", oldId);
        deactivate(from);
    }

    Set<String> activePaths() {
        return new HashSet<>(jdbc.queryForList("SELECT path FROM links WHERE active = TRUE", String.class));
    }

    void synchronize(Set<String> known, Set<String> paths) {
        var missing = paths.stream().filter(path -> !known.contains(path)).toList();
        if (!missing.isEmpty()) jdbc.batchUpdate(UPSERT, missing, 250, (statement, path) -> {
            statement.setString(1, PublicPageCatalog.ORIGIN + path);
            statement.setString(2, path);
        });
        for (String path : known) {
            if (!paths.contains(path) && PublicPageCatalog.isDetail(path)) deactivate(path);
        }
    }

    public void record(String path) {
        jdbc.update("""
                INSERT INTO link_daily_visits (link_id, visit_date, visits)
                SELECT id, ?, 1 FROM links WHERE path = ? AND active = TRUE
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
                WHERE l.active = TRUE
                GROUP BY l.id, l.url, l.path ORDER BY
                """ + order, (rs, rowNum) -> new Row(rs.getString("path"), rs.getLong("period_views"), rs.getLong("total_views")), from, to);
    }

    public record Row(String path, long periodViews, long totalViews) {}
}