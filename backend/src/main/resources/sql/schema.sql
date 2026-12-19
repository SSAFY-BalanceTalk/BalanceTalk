--user테이블
CREATE TABLE users (
                       user_id           BIGINT       NOT NULL AUTO_INCREMENT,
                       provider          VARCHAR(20)  NOT NULL,              -- 'GOOGLE'
                       provider_id       VARCHAR(255) NOT NULL,              -- 구글 sub
                       email             VARCHAR(255) NOT NULL,
                       nickname          VARCHAR(12)  NULL,                  -- 최초 로그인 시 NULL
                       profile_image_url VARCHAR(512) NULL,
                       role              VARCHAR(20)  NOT NULL DEFAULT 'USER',
                       status            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
                       created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       deleted_at        DATETIME     NULL
                       PRIMARY KEY (user_id),
                       UNIQUE KEY uk_users_provider (provider, provider_id)
)