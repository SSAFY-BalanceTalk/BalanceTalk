--user테이블
CREATE TABLE users (
                       id           BIGINT       NOT NULL AUTO_INCREMENT,
                       provider          VARCHAR(20)  NOT NULL,              -- 'GOOGLE'
                       provider_id       VARCHAR(255) NOT NULL,              -- 구글 sub
                       email             VARCHAR(255) NOT NULL,
                       nickname          VARCHAR(12)  NULL,                  -- 최초 로그인 시 NULL
                       profile_image_url VARCHAR(512) NULL,
                       role              VARCHAR(20)  NOT NULL DEFAULT 'USER',
                       status            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
                       created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       deleted_at        DATETIME     NULL,
                       PRIMARY KEY (id),
                       UNIQUE KEY uk_users_provider (provider, provider_id)
);

-- 카테고리
CREATE TABLE categories
(
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    name          VARCHAR(20) NOT NULL,
    display_order INT         NOT NULL DEFAULT 0,
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name)
);

CREATE TABLE topics
(
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    category_id  BIGINT       NOT NULL,
    question     VARCHAR(100) NOT NULL,
    assumptions  VARCHAR(500) NULL,
    side_a_label VARCHAR(50)  NOT NULL,
    side_b_label VARCHAR(50)  NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / DELETED
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY          idx_topics_category_status (category_id, status),
    CONSTRAINT fk_topics_category FOREIGN KEY (category_id) REFERENCES categories (id)
);
CREATE TABLE collected_cards
(
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    user_id          BIGINT       NOT NULL,
    game_id          BIGINT       NOT NULL,
    topic_id         BIGINT       NULL,
    category_name    VARCHAR(20)  NOT NULL,
    topic_question   VARCHAR(100) NOT NULL,
    my_claim         VARCHAR(50)  NOT NULL,
    my_claim_image_url VARCHAR(255) NULL,
    opponent_claim   VARCHAR(50)  NOT NULL,
    score            TINYINT      NOT NULL,
    opening_argument VARCHAR(500) NULL,
    ai_summary       VARCHAR(500) NULL,
    closing_argument VARCHAR(500) NULL,
    acquired_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cards_game (game_id),
    KEY              idx_cards_user_acquired (user_id, acquired_at),
    CONSTRAINT fk_cards_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_cards_topic FOREIGN KEY (topic_id) REFERENCES topics (id)
);




-- AI 판정 (경기당 1건. games 테이블이 생기면 game_id에 FK 추가)
CREATE TABLE judgments
(
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    game_id        BIGINT       NOT NULL,
    status         VARCHAR(20)  NOT NULL,              -- PROCESSING / COMPLETED / FAILED
    winner_side    CHAR(1)      NULL,                  -- A / B
    winner_user_id BIGINT       NULL,
    score_a        TINYINT      NULL,
    score_b        TINYINT      NULL,
    summary        VARCHAR(500) NULL,                  -- 종합 평가
    detail         JSON         NULL,                  -- 항목별 점수와 사유
    error_reason   VARCHAR(500) NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_judgments_game (game_id),
    CONSTRAINT fk_judgments_winner FOREIGN KEY (winner_user_id) REFERENCES users (id)
);

-- 단계별 AI 요약 (지금은 FREE_DEBATE만 저장)
CREATE TABLE game_stage_summaries
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    game_id    BIGINT       NOT NULL,
    stage      VARCHAR(20)  NOT NULL,                  -- OPENING / FREE_DEBATE / CLOSING
    summary_a  VARCHAR(500) NOT NULL,
    summary_b  VARCHAR(500) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_stage_summaries_game_stage (game_id, stage)
);

INSERT INTO categories (name, display_order) VALUES
    ('연애', 1), ('일상', 2), ('if', 3), ('직장/학교', 4), ('음식', 5), ('매운맛', 6);

INSERT INTO topics (category_id, question, assumptions, side_a_label, side_b_label) VALUES
                        (5, '탕수육, 어떻게 먹어야 할까?', NULL, '부먹', '찍먹'),
                        (5, '냉면은 무엇을 시킬까?', NULL, '물냉면', '비빔냉면'),
                        (4, '어떤 직장을 고를까?', '연봉 외 조건은 같다', '재택근무 연봉 4천', '매일 출근 연봉 5천'),
                        (3, '정복전쟁에서 누가 이길까?', '같은 병력과 시대 조건', '아서왕', '칭기즈칸'),
                        (1, '어떤 애인이 좋을까?', NULL, '하루 종일 연락하는 애인', '하루 한 번만 연락하는 애인');

