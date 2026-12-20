CREATE TABLE IF NOT EXISTS links (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    url VARCHAR(512) NOT NULL,
    path VARCHAR(512) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS link_daily_visits (
    link_id BIGINT NOT NULL,
    visit_date DATE NOT NULL,
    visits BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (link_id, visit_date),
    FOREIGN KEY (link_id) REFERENCES links(id)
);