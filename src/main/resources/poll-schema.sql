CREATE TABLE IF NOT EXISTS carpmap2_polls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question VARCHAR(240) NOT NULL,
    max_choices INT NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE IF NOT EXISTS carpmap2_poll_options (
    poll_id BIGINT NOT NULL,
    option_id INT NOT NULL,
    label VARCHAR(120) NOT NULL,
    PRIMARY KEY (poll_id, option_id),
    FOREIGN KEY (poll_id) REFERENCES carpmap2_polls(id)
);
CREATE TABLE IF NOT EXISTS carpmap2_poll_votes (
    poll_id BIGINT NOT NULL,
    voter_key VARCHAR(270) NOT NULL,
    PRIMARY KEY (poll_id, voter_key),
    FOREIGN KEY (poll_id) REFERENCES carpmap2_polls(id)
);
CREATE TABLE IF NOT EXISTS carpmap2_poll_vote_options (
    poll_id BIGINT NOT NULL,
    voter_key VARCHAR(270) NOT NULL,
    option_id INT NOT NULL,
    PRIMARY KEY (poll_id, voter_key, option_id),
    FOREIGN KEY (poll_id, voter_key) REFERENCES carpmap2_poll_votes(poll_id, voter_key),
    FOREIGN KEY (poll_id, option_id) REFERENCES carpmap2_poll_options(poll_id, option_id)
);
