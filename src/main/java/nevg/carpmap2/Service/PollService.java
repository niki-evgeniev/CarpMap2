package nevg.carpmap2.Service;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Statement;
import java.util.*;

@Service
public class PollService {
    private final JdbcTemplate jdbc;

    public PollService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void initialize() {
        new ResourceDatabasePopulator(new ClassPathResource("poll-schema.sql"))
                .execute(Objects.requireNonNull(jdbc.getDataSource()));
    }

    public record Option(int id, String label, int votes, boolean selected) {
        public long percent(int total) {
            return total == 0 ? 0 : Math.round(100.0 * votes / total);
        }
    }

    public record Poll(long id, String question, int maxChoices, boolean enabled, int total, List<Option> options) {
        public boolean voted() {
            return options.stream().anyMatch(Option::selected);
        }
    }

    public List<Poll> list(boolean activeOnly, String voter) {
        String sql = """
                SELECT p.id, p.question, p.max_choices, p.enabled, o.option_id, o.label,
                       (SELECT COUNT(*) FROM carpmap2_poll_votes v WHERE v.poll_id=p.id) AS participants,
                       COUNT(c.voter_key) AS votes,
                       MAX(CASE WHEN c.voter_key=? THEN 1 ELSE 0 END) AS chosen
                FROM carpmap2_polls p
                JOIN carpmap2_poll_options o ON o.poll_id=p.id
                LEFT JOIN carpmap2_poll_vote_options c ON c.poll_id=p.id AND c.option_id=o.option_id
                WHERE p.enabled=TRUE OR ?=FALSE
                GROUP BY p.id, p.question, p.max_choices, p.enabled, o.option_id, o.label
                ORDER BY p.enabled DESC, p.id DESC, o.option_id
                """;
        return jdbc.query(sql, rs -> {
            List<Poll> polls = new ArrayList<>();
            while (rs.next()) {
                long id = rs.getLong("id");
                if (polls.isEmpty() || polls.getLast().id() != id) {
                    polls.add(new Poll(id, rs.getString("question"), rs.getInt("max_choices"),
                            rs.getBoolean("enabled"), rs.getInt("participants"), new ArrayList<>()));
                }
                polls.getLast().options().add(new Option(rs.getInt("option_id"), rs.getString("label"),
                        rs.getInt("votes"), rs.getBoolean("chosen")));
            }
            return polls;
        }, voter, activeOnly);
    }

    @Transactional
    public long create(String question, String answers, int maxChoices) {
        List<String> options = answers.lines().map(String::strip).filter(s -> !s.isBlank()).toList();
        if (question.isBlank() || question.strip().length() > 240 || options.size() < 2 || options.size() > 20
                || options.stream().anyMatch(s -> s.length() > 120)
                || options.stream().map(s -> s.toLowerCase(Locale.ROOT)).distinct().count() != options.size()
                || maxChoices < 1 || maxChoices > options.size()) {
            throw new IllegalArgumentException("Попълнете въпрос и от 2 до 20 различни отговора до 120 знака. "
                    + "Лимитът трябва да е между 1 и броя на отговорите.");
        }
        var keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var ps = connection.prepareStatement("INSERT INTO carpmap2_polls (question, max_choices) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, question.strip());
            ps.setInt(2, maxChoices);
            return ps;
        }, keys);
        long id = Objects.requireNonNull(keys.getKey()).longValue();
        for (int i = 0; i < options.size(); i++) {
            jdbc.update("INSERT INTO carpmap2_poll_options (poll_id, option_id, label) VALUES (?, ?, ?)",
                    id, i + 1, options.get(i));
        }
        return id;
    }

    @Transactional
    public void setEnabled(long id, boolean enabled) {
        // Serialize switches so two administrators cannot publish two polls at once.
        var ids = jdbc.queryForList("SELECT id FROM carpmap2_polls ORDER BY id FOR UPDATE", Long.class);
        if (!ids.contains(id)) throw new IllegalArgumentException("Анкетата не съществува.");
        if (enabled) jdbc.update("UPDATE carpmap2_polls SET enabled=FALSE WHERE enabled=TRUE");
        jdbc.update("UPDATE carpmap2_polls SET enabled=? WHERE id=?", enabled, id);
    }

    @Transactional
    public boolean vote(long id, String voter, List<Integer> choices) {
        var limits = jdbc.queryForList("SELECT max_choices FROM carpmap2_polls WHERE id=? AND enabled=TRUE FOR UPDATE",
                Integer.class, id);
        if (limits.isEmpty() || choices.isEmpty() || choices.size() > limits.getFirst()
                || new HashSet<>(choices).size() != choices.size()) return false;
        var valid = jdbc.queryForList("SELECT option_id FROM carpmap2_poll_options WHERE poll_id=?", Integer.class, id);
        if (!valid.containsAll(choices)) return false;
        if (jdbc.queryForObject("SELECT COUNT(*) FROM carpmap2_poll_votes WHERE poll_id=? AND voter_key=?",
                Integer.class, id, voter) != 0) return false;

        jdbc.update("INSERT INTO carpmap2_poll_votes (poll_id, voter_key) VALUES (?, ?)", id, voter);
        for (int choice : choices) {
            jdbc.update("INSERT INTO carpmap2_poll_vote_options (poll_id, voter_key, option_id) VALUES (?, ?, ?)",
                    id, voter, choice);
        }
        return true;
    }
}
