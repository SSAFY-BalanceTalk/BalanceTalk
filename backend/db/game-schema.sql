-- Apply after room-schema.sql.
CREATE TABLE IF NOT EXISTS games (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    question VARCHAR(100) NOT NULL,
    assumptions VARCHAR(500),
    side_a_label VARCHAR(50) NOT NULL,
    side_b_label VARCHAR(50) NOT NULL,
    opening_seconds INT NOT NULL,
    debate_seconds INT NOT NULL,
    closing_seconds INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    stage VARCHAR(20) NOT NULL,
    started_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    stage_ends_at TIMESTAMP(3) NOT NULL,
    FOREIGN KEY (room_id) REFERENCES rooms(id),
    FOREIGN KEY (topic_id) REFERENCES topics(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS game_players (
    game_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    side CHAR(1) NOT NULL,
    skip_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (game_id, user_id),
    UNIQUE (game_id, side),
    FOREIGN KEY (game_id) REFERENCES games(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;
