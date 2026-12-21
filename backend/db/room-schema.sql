-- Apply after the users, categories and topics tables have been created.
CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    selected_topic_id BIGINT NULL, -- NULL means random selection at game start
    title VARCHAR(30) NOT NULL,
    visibility VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    password_hash VARCHAR(100),
    invite_code VARCHAR(20) UNIQUE,
    opening_seconds INT NOT NULL,
    debate_seconds INT NOT NULL,
    closing_seconds INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    closed_at DATETIME,
    FOREIGN KEY (category_id) REFERENCES categories (id),
    FOREIGN KEY (selected_topic_id) REFERENCES topics (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS room_members (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    seat_no TINYINT NOT NULL,
    is_host BOOLEAN NOT NULL,
    is_ready BOOLEAN NOT NULL DEFAULT FALSE,
    joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id),
    UNIQUE (room_id, seat_no),
    FOREIGN KEY (room_id) REFERENCES rooms (id),
    FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;
