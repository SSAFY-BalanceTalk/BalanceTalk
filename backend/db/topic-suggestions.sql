-- 이미 쓰고 있는 DB에 주제 제안 테이블을 추가합니다. 한 번만 실행합니다.
-- 새 DB는 all-create.sql에 들어 있으므로 실행하지 않아도 됩니다.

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

-- 관리자 지정: 아래에서 이메일을 바꿔 실행한 뒤, 사이트에서 로그아웃하고 다시 로그인합니다.
-- UPDATE users SET role = 'ADMIN' WHERE email = '관리자로 쓸 구글 이메일';
