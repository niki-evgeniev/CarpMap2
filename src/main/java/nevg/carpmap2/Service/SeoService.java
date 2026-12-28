package nevg.carpmap2.Service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class SeoService {
    private static final String SITE = "https://carpmap.bg";
    private final JdbcTemplate jdbc;

    public SeoService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public enum Kind {
        RESERVOIR("reservoir", "reservoirs", "carpmap2_reservoir_seo", "CASE WHEN load_from_disk THEN main_url_from_disk ELSE main_url_image END", "/reservoirs/"),
        FISH("fish", "fish_list", "carpmap2_fish_seo", "image_url", "/fish-list-type/"),
        PAGE("page", null, "carpmap2_page_seo", null, null);
        final String key, source, table, image, path;
        Kind(String key, String source, String table, String image, String path) {
            this.key = key; this.source = source; this.table = table; this.image = image; this.path = path;
        }
        public static Kind parse(String key) {
            for (Kind kind : values()) if (kind.key.equals(key)) return kind;
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        new ResourceDatabasePopulator(new ClassPathResource("seo-schema.sql")).execute(Objects.requireNonNull(jdbc.getDataSource()));
        synchronize();
    }

    public void synchronize() {
        for (var page : PageSeoCatalog.PAGES) insertPageIfMissing(page);
        for (Kind kind : Kind.values()) {
            if (kind == Kind.PAGE) continue;
            for (Source source : jdbc.query("SELECT id, name, url_name, " + kind.image + " AS image FROM " + kind.source
                    + " WHERE NOT EXISTS (SELECT 1 FROM " + kind.table + " s WHERE s.entity_id = " + kind.source + ".id)",
                    (rs, row) -> new Source(rs.getLong("id"), rs.getString("name"), rs.getString("url_name"), rs.getString("image")))) {
                insert(kind, source);
            }
        }
    }

    private Source source(Kind kind, String slug) {
        return jdbc.query("SELECT id, name, url_name, " + kind.image + " AS image FROM " + kind.source + " WHERE url_name = ?",
                (rs, row) -> new Source(rs.getLong("id"), rs.getString("name"), rs.getString("url_name"), rs.getString("image")), slug)
                .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Seo get(Kind kind, String slug) {
        if (kind == Kind.PAGE) return getPage(slug);
        Source source = source(kind, slug);
        var rows = jdbc.query("SELECT * FROM " + kind.table + " WHERE entity_id = ?", (rs, row) -> new Seo(rs.getString("title"), rs.getString("description"), rs.getString("keywords"), rs.getString("image_url"), rs.getBoolean("manually_edited"), rs.getTimestamp("updated_at").toLocalDateTime()), source.id());
        if (!rows.isEmpty()) return rows.getFirst();
        insert(kind, source);
        return get(kind, slug);
    }

    private void insert(Kind kind, Source source) {
        Seo seo = defaults(kind, source);
        try {
            jdbc.update("INSERT INTO " + kind.table + " (entity_id,title,description,keywords,image_url) VALUES (?,?,?,?,?)", source.id(), seo.title(), seo.description(), seo.keywords(), seo.imageUrl());
        } catch (DuplicateKeyException ignored) { /* Another request already created the defaults. */ }
    }

    private Seo defaults(Kind kind, Source source) {
        String name = source.name();
        String image = absoluteImage(source.image());
        if (kind == Kind.RESERVOIR) return new Seo("Язовир " + name + " - Carpmap.bg", "Язовир " + name + " – актуален обем вода, карта, риболовни условия, видове риби и снимки. Полезна информация за вашия следващ риболов.", "язовир, информация за язовир, обем, графика на състоянието на водата, наличен обем ,места за риболов в българия, водоеми, " + name, image, false, null);
        return new Seo("Информация за рибата " + name + " - Carpmap.bg", "Всичко за рибата " + name + "! Вижте снимки, местообитание, хранителни навици и други интересни факти.", "риба, информация за риба, срещани риби в българия, видове риби, " + name, image, false, null);
    }

    public static String absoluteImage(String image) {
        if (image == null || image.isBlank()) return "";
        if (image.startsWith("https://") || image.startsWith("http://")) return image;
        return SITE + (image.startsWith("/") ? image : "/" + image);
    }

    public void save(Kind kind, String slug, Seo seo, boolean manual) {
        if (kind == Kind.PAGE) {
            getPage(slug);
            jdbc.update("UPDATE carpmap2_page_seo SET title=?, description=?, keywords=?, image_url=?, manually_edited=?, updated_at=CURRENT_TIMESTAMP WHERE slug=?", seo.title(), seo.description(), seo.keywords(), seo.imageUrl(), manual, slug);
            return;
        }
        Source source = source(kind, slug);
        get(kind, slug);
        jdbc.update("UPDATE " + kind.table + " SET title=?, description=?, keywords=?, image_url=?, manually_edited=?, updated_at=CURRENT_TIMESTAMP WHERE entity_id=?", seo.title(), seo.description(), seo.keywords(), seo.imageUrl(), manual, source.id());
    }

    public void refreshFishDefaults(String slug) {
        Source fish = source(Kind.FISH, slug);
        Seo data = defaults(Kind.FISH, fish);
        jdbc.update("""
                UPDATE carpmap2_fish_seo SET title=?, description=?, keywords=?, image_url=?, updated_at=CURRENT_TIMESTAMP
                WHERE entity_id=? AND manually_edited=FALSE
                """, data.title(), data.description(), data.keywords(), data.imageUrl(), fish.id());
    }

    public void reset(Kind kind, String slug) { save(kind, slug, kind == Kind.PAGE ? PageSeoCatalog.bySlug(slug).defaults() : defaults(kind, source(kind, slug)), false); }
    public String name(Kind kind, String slug) { return kind == Kind.PAGE ? PageSeoCatalog.bySlug(slug).name() : source(kind, slug).name(); }
    public String path(Kind kind, String slug) { return kind == Kind.PAGE ? PageSeoCatalog.bySlug(slug).path() : kind.path + slug; }

    public List<Entry> all() {
        synchronize();
        List<Entry> entries = new ArrayList<>();
        for (var page : PageSeoCatalog.PAGES) entries.add(new Entry("page", page.name(), page.slug(), getPage(page.slug())));
        for (Kind kind : Kind.values()) {
            if (kind == Kind.PAGE) continue;
            entries.addAll(jdbc.query("SELECT e.name,e.url_name,s.* FROM " + kind.source + " e JOIN " + kind.table + " s ON e.id=s.entity_id ORDER BY e.name",
                    (rs, row) -> new Entry(kind.key, rs.getString("name"), rs.getString("url_name"), new Seo(rs.getString("title"), rs.getString("description"), rs.getString("keywords"), rs.getString("image_url"), rs.getBoolean("manually_edited"), rs.getTimestamp("updated_at").toLocalDateTime()))));
        }
        return entries;
    }

    private void insertPageIfMissing(PageSeoCatalog.Page page) {
        if (Boolean.TRUE.equals(jdbc.queryForObject("SELECT CASE WHEN COUNT(*) > 0 THEN TRUE ELSE FALSE END FROM carpmap2_page_seo WHERE slug=?", Boolean.class, page.slug()))) return;
        Seo seo = page.defaults();
        try {
            jdbc.update("INSERT INTO carpmap2_page_seo (slug,title,description,keywords,image_url) VALUES (?,?,?,?,?)", page.slug(), seo.title(), seo.description(), seo.keywords(), seo.imageUrl());
        } catch (DuplicateKeyException ignored) { /* Another request created the defaults. */ }
    }
    private Seo getPage(String slug) {
        var page = PageSeoCatalog.bySlug(slug);
        var rows = jdbc.query("SELECT * FROM carpmap2_page_seo WHERE slug=?", (rs, row) -> new Seo(rs.getString("title"), rs.getString("description"), rs.getString("keywords"), rs.getString("image_url"), rs.getBoolean("manually_edited"), rs.getTimestamp("updated_at").toLocalDateTime()), slug);
        if (!rows.isEmpty()) return rows.getFirst();
        insertPageIfMissing(page);
        return getPage(slug);
    }

    private record Source(long id, String name, String slug, String image) {}
    public record Seo(String title, String description, String keywords, String imageUrl, boolean manuallyEdited, LocalDateTime updatedAt) {}
    public record Entry(String kind, String name, String slug, Seo seo) {}
}