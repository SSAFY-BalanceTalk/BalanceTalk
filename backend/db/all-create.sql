-- BalanceTalk 전체 테이블 생성 (테이블 14개)
-- 비어 있는 DB에서 한 번 실행합니다. 그다음 all-mock-data.sql을 실행합니다.
-- 이 파일은 기존 테이블이나 데이터를 지우지 않습니다. 같은 이름의 테이블이 이미 있으면 1050 오류가 납니다.
--
-- game-schema.sql, argument-schema.sql, chat-schema.sql의 테이블도 들어 있으니 따로 실행하지 않아도 됩니다.
-- 그 세 파일은 백엔드 테스트가 읽으므로 지우지 말고, 구조를 바꿀 때는 이 파일과 함께 고칩니다.

SET NAMES utf8mb4;

-- 1. 회원
CREATE TABLE users
(
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    provider          VARCHAR(20)  NOT NULL,                  -- 'GOOGLE'
    provider_id       VARCHAR(255) NOT NULL,                  -- 구글 sub
    email             VARCHAR(255) NOT NULL,
    nickname          VARCHAR(12)  NULL,                      -- 최초 로그인 시 NULL
    profile_image_url VARCHAR(512) NULL,
    role              VARCHAR(20)  NOT NULL DEFAULT 'USER',
    status            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / DELETED
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at        DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_provider (provider, provider_id)
) ENGINE = InnoDB;

-- 2. 카테고리
CREATE TABLE categories
(
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    name          VARCHAR(20) NOT NULL,
    display_order INT         NOT NULL DEFAULT 0,
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name)
) ENGINE = InnoDB;

-- 3. 주제
CREATE TABLE topics
(
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    category_id      BIGINT       NOT NULL,
    question         VARCHAR(100) NOT NULL,
    assumptions      VARCHAR(500) NULL,
    side_a_label     VARCHAR(50)  NOT NULL,
    side_b_label     VARCHAR(50)  NOT NULL,
    side_a_image_url VARCHAR(255) NULL,                      -- 예: /cards/food-1-a.webp (없으면 자동 그림)
    side_b_image_url VARCHAR(255) NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / DELETED
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_topics_category_status (category_id, status),
    CONSTRAINT fk_topics_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE = InnoDB;

-- 4. 방
CREATE TABLE rooms
(
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    category_id       BIGINT       NOT NULL,
    selected_topic_id BIGINT       NULL,     -- NULL이면 게임 시작 때 랜덤 선택
    title             VARCHAR(30)  NOT NULL,
    visibility        VARCHAR(10)  NOT NULL, -- PUBLIC / PRIVATE
    status            VARCHAR(20)  NOT NULL, -- WAITING / PLAYING / CLOSED
    password_hash     VARCHAR(100) NULL,     -- 비공개방 비밀번호(BCrypt)
    invite_code       VARCHAR(20)  NULL,
    opening_seconds   INT          NOT NULL,
    debate_seconds    INT          NOT NULL,
    closing_seconds   INT          NOT NULL,
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    closed_at         DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_rooms_invite_code (invite_code),
    CONSTRAINT fk_rooms_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_rooms_topic FOREIGN KEY (selected_topic_id) REFERENCES topics (id)
) ENGINE = InnoDB;

-- 5. 방 참가자 (한 사람은 방 하나에만 들어갈 수 있음)
CREATE TABLE room_members
(
    id        BIGINT   NOT NULL AUTO_INCREMENT,
    room_id   BIGINT   NOT NULL,
    user_id   BIGINT   NOT NULL,
    seat_no   TINYINT  NOT NULL,
    is_host   BOOLEAN  NOT NULL,
    is_ready  BOOLEAN  NOT NULL DEFAULT FALSE,
    joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_room_members_user (user_id),
    UNIQUE KEY uk_room_members_seat (room_id, seat_no),
    CONSTRAINT fk_room_members_room FOREIGN KEY (room_id) REFERENCES rooms (id),
    CONSTRAINT fk_room_members_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB;

-- 6. 게임 (주제 문구와 시간은 시작할 때 복사)
CREATE TABLE games
(
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    room_id         BIGINT       NOT NULL,
    category_id     BIGINT       NOT NULL,
    topic_id        BIGINT       NOT NULL,
    question        VARCHAR(100) NOT NULL,
    assumptions     VARCHAR(500) NULL,
    side_a_label    VARCHAR(50)  NOT NULL,
    side_b_label    VARCHAR(50)  NOT NULL,
    opening_seconds INT          NOT NULL,
    debate_seconds  INT          NOT NULL,
    closing_seconds INT          NOT NULL,
    status          VARCHAR(20)  NOT NULL, -- PLAYING / JUDGING / FINISHED / JUDGMENT_FAILED / CANCELLED
    stage           VARCHAR(20)  NOT NULL, -- OPENING / FREE_DEBATE / CLOSING
    started_at      TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    stage_ends_at   TIMESTAMP(3) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_games_room FOREIGN KEY (room_id) REFERENCES rooms (id),
    CONSTRAINT fk_games_topic FOREIGN KEY (topic_id) REFERENCES topics (id)
) ENGINE = InnoDB;

-- 7. 게임 참가자와 A/B 역할
CREATE TABLE game_players
(
    game_id     BIGINT  NOT NULL,
    user_id     BIGINT  NOT NULL,
    side        CHAR(1) NOT NULL, -- A / B
    skip_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (game_id, user_id),
    UNIQUE KEY uk_game_players_side (game_id, side),
    CONSTRAINT fk_game_players_game FOREIGN KEY (game_id) REFERENCES games (id),
    CONSTRAINT fk_game_players_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB;

-- 8. 입론과 최후 변론
CREATE TABLE arguments
(
    game_id      BIGINT       NOT NULL,
    user_id      BIGINT       NOT NULL,
    stage        VARCHAR(20)  NOT NULL, -- OPENING / CLOSING
    content      VARCHAR(500) NOT NULL,
    submitted_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (game_id, user_id, stage),
    CONSTRAINT fk_arguments_player FOREIGN KEY (game_id, user_id) REFERENCES game_players (game_id, user_id),
    CONSTRAINT ck_arguments_stage CHECK (CASE stage WHEN 'OPENING' THEN 1 WHEN 'CLOSING' THEN 1 ELSE 0 END = 1)
) ENGINE = InnoDB;

-- 9. 자유토론 채팅
CREATE TABLE chat_messages
(
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    game_id           BIGINT       NOT NULL,
    user_id           BIGINT       NOT NULL,
    client_message_id CHAR(36)     NOT NULL, -- 중복 전송 방지용 UUID
    content           VARCHAR(300) NOT NULL,
    created_at        TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    UNIQUE KEY uk_chat_client_message (game_id, user_id, client_message_id),
    KEY idx_chat_history (game_id, id),
    CONSTRAINT fk_chat_player FOREIGN KEY (game_id, user_id) REFERENCES game_players (game_id, user_id)
) ENGINE = InnoDB;

-- 10. 단계별 AI 요약 (지금은 FREE_DEBATE만 저장)
CREATE TABLE game_stage_summaries
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    game_id    BIGINT       NOT NULL,
    stage      VARCHAR(20)  NOT NULL, -- OPENING / FREE_DEBATE / CLOSING
    summary_a  VARCHAR(500) NOT NULL,
    summary_b  VARCHAR(500) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_stage_summaries_game_stage (game_id, stage),
    CONSTRAINT fk_stage_summaries_game FOREIGN KEY (game_id) REFERENCES games (id)
) ENGINE = InnoDB;

-- 11. AI 판정 (경기당 1건)
CREATE TABLE judgments
(
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    game_id        BIGINT       NOT NULL,
    status         VARCHAR(20)  NOT NULL, -- PROCESSING / COMPLETED / FAILED
    winner_side    CHAR(1)      NULL,     -- A / B
    winner_user_id BIGINT       NULL,
    score_a        TINYINT      NULL,
    score_b        TINYINT      NULL,
    summary        VARCHAR(500) NULL,     -- 종합 평가
    detail         JSON         NULL,     -- 항목별 점수와 사유
    error_reason   VARCHAR(500) NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_judgments_game (game_id),
    CONSTRAINT fk_judgments_game FOREIGN KEY (game_id) REFERENCES games (id),
    CONSTRAINT fk_judgments_winner FOREIGN KEY (winner_user_id) REFERENCES users (id)
) ENGINE = InnoDB;

-- 12. 승리 카드 (경기당 1장, 내용은 획득할 때 복사)
CREATE TABLE collected_cards
(
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    user_id            BIGINT       NOT NULL,
    game_id            BIGINT       NOT NULL,
    topic_id           BIGINT       NULL,
    category_name      VARCHAR(20)  NOT NULL,
    topic_question     VARCHAR(100) NOT NULL,
    my_claim           VARCHAR(50)  NOT NULL,
    my_claim_image_url VARCHAR(255) NULL,
    opponent_claim     VARCHAR(50)  NOT NULL,
    opponent_nickname  VARCHAR(12)  NULL, -- 획득 당시 상대 닉네임
    score              TINYINT      NOT NULL,
    opening_argument   VARCHAR(500) NULL,
    ai_summary         VARCHAR(500) NULL,
    closing_argument   VARCHAR(500) NULL,
    acquired_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cards_game (game_id),
    KEY idx_cards_user_acquired (user_id, acquired_at),
    CONSTRAINT fk_cards_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_cards_game FOREIGN KEY (game_id) REFERENCES games (id),
    CONSTRAINT fk_cards_topic FOREIGN KEY (topic_id) REFERENCES topics (id)
) ENGINE = InnoDB;

-- 13. 로그인 유지용 Refresh Token (로그인한 브라우저마다 1건, 원문 대신 해시 저장)
CREATE TABLE refresh_tokens
(
    id         BIGINT   NOT NULL AUTO_INCREMENT,
    user_id    BIGINT   NOT NULL,
    token_hash CHAR(64) NOT NULL, -- SHA-256 16진수
    expires_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_tokens_hash (token_hash),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB;

-- 14. 사용자가 제안한 주제 (승인하면 topics로 복사)
CREATE TABLE topic_suggestions
(
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    user_id          BIGINT       NOT NULL,                   -- 제안한 회원
    category_id      BIGINT       NOT NULL,
    question         VARCHAR(100) NOT NULL,
    assumptions      VARCHAR(500) NULL,
    side_a_label     VARCHAR(50)  NOT NULL,
    side_b_label     VARCHAR(50)  NOT NULL,
    side_a_image_url VARCHAR(255) NULL,
    side_b_image_url VARCHAR(255) NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING', -- PENDING / APPROVED / REJECTED
    reject_reason    VARCHAR(200) NULL,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at      DATETIME     NULL,
    PRIMARY KEY (id),
    KEY idx_topic_suggestions_status (status),
    CONSTRAINT fk_topic_suggestions_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_topic_suggestions_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE = InnoDB;
