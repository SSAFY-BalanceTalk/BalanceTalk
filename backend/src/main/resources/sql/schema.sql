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


INSERT INTO categories (name, display_order) VALUES
    ('연애', 1), ('일상', 2), ('if', 3), ('직장/학교', 4), ('음식', 5), ('매운맛', 6);

INSERT INTO topics (category_id, question, assumptions, side_a_label, side_b_label) VALUES
                        (5, '탕수육, 어떻게 먹어야 할까?', NULL, '부먹', '찍먹'),
                        (5, '냉면은 무엇을 시킬까?', NULL, '물냉면', '비빔냉면'),
                        (4, '어떤 직장을 고를까?', '연봉 외 조건은 같다', '재택근무 연봉 4천', '매일 출근 연봉 5천'),
                        (3, '정복전쟁에서 누가 이길까?', '같은 병력과 시대 조건', '아서왕', '칭기즈칸'),
                        (1, '어떤 애인이 좋을까?', NULL, '하루 종일 연락하는 애인', '하루 한 번만 연락하는 애인');