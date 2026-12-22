-- Apply after game-schema.sql.
CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    game_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    client_message_id CHAR(36) NOT NULL,
    content VARCHAR(300) NOT NULL,
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    UNIQUE (game_id, user_id, client_message_id),
    INDEX idx_chat_history (game_id, id),
    FOREIGN KEY (game_id, user_id) REFERENCES game_players(game_id, user_id)
) ENGINE=InnoDB;
