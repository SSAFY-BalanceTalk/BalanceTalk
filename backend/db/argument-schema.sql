-- Apply after game-schema.sql.
CREATE TABLE IF NOT EXISTS arguments (
    game_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    stage VARCHAR(20) NOT NULL,
    content VARCHAR(500) NOT NULL,
    submitted_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (game_id, user_id, stage),
    FOREIGN KEY (game_id, user_id) REFERENCES game_players(game_id, user_id),
    CHECK (CASE stage WHEN 'OPENING' THEN 1 WHEN 'CLOSING' THEN 1 ELSE 0 END = 1)
) ENGINE=InnoDB;
