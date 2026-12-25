package nevg.carpmap2.Service;

import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ProfilePreferences {
    private final JdbcTemplate jdbc;

    public ProfilePreferences(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    void initialize() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS carpmap2_profile_preferences (
                    user_id BIGINT PRIMARY KEY,
                    about VARCHAR(240),
                    changes_made BOOLEAN NOT NULL DEFAULT TRUE,
                    new_products BOOLEAN NOT NULL DEFAULT FALSE,
                    pro_offers BOOLEAN NOT NULL DEFAULT FALSE,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                )
                """);
    }

    public record Preferences(String about, boolean changesMade, boolean newProducts, boolean proOffers) {}

    public Preferences get(long userId) {
        return jdbc.query("SELECT * FROM carpmap2_profile_preferences WHERE user_id = ?",
                (rs, row) -> new Preferences(rs.getString("about"), rs.getBoolean("changes_made"),
                        rs.getBoolean("new_products"), rs.getBoolean("pro_offers")), userId)
                .stream().findFirst().orElse(new Preferences("", true, false, false));
    }

    public void saveAbout(long userId, String about) {
        jdbc.update("""
                INSERT INTO carpmap2_profile_preferences (user_id, about) VALUES (?, ?)
                ON DUPLICATE KEY UPDATE about = ?
                """, userId, about, about);
    }

    public void saveNotifications(long userId, boolean changes, boolean products, boolean offers) {
        jdbc.update("""
                INSERT INTO carpmap2_profile_preferences (user_id, changes_made, new_products, pro_offers)
                VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE changes_made = ?, new_products = ?, pro_offers = ?
                """, userId, changes, products, offers, changes, products, offers);
    }
}
