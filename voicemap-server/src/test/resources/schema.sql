-- H2 test schema (simplified from MySQL schema)
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    openid          VARCHAR(64)     NOT NULL,
    nickname        VARCHAR(20)     NOT NULL DEFAULT '声音旅行者',
    avatar_url      VARCHAR(512)    NOT NULL DEFAULT '',
    status          TINYINT         NOT NULL DEFAULT 1,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sounds (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    lng             DECIMAL(10, 7)  NOT NULL,
    lat             DECIMAL(10, 7)  NOT NULL,
    emotion_tag     VARCHAR(16)     NOT NULL,
    weather         VARCHAR(16)     DEFAULT NULL,
    description     VARCHAR(200)    DEFAULT NULL,
    audio_url       VARCHAR(512)    NOT NULL,
    waveform_url    VARCHAR(512)    DEFAULT NULL,
    duration        DECIMAL(8, 2)   NOT NULL DEFAULT 0,
    decibel         DECIMAL(6, 2)   NOT NULL DEFAULT 0,
    is_private      TINYINT(1)      NOT NULL DEFAULT 0,
    audit_status    VARCHAR(16)     NOT NULL DEFAULT 'pending',
    is_seed         TINYINT(1)      NOT NULL DEFAULT 0,
    recorded_at     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at      TIMESTAMP       DEFAULT NULL
);

CREATE TABLE IF NOT EXISTS postcards (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    sound_id        BIGINT          NOT NULL,
    share_code      VARCHAR(32)     NOT NULL,
    image_url       VARCHAR(512)    NOT NULL DEFAULT '',
    poster_url      VARCHAR(512)    DEFAULT NULL,
    text_content    VARCHAR(100)    DEFAULT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS reports (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    reporter_id     BIGINT          NOT NULL,
    sound_id        BIGINT          NOT NULL,
    reason          VARCHAR(32)     NOT NULL,
    description     VARCHAR(500)    DEFAULT NULL,
    status          VARCHAR(16)     NOT NULL DEFAULT 'pending',
    admin_note      VARCHAR(500)    DEFAULT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS drafts (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    audio_url       VARCHAR(512)    NOT NULL,
    emotion_tag     VARCHAR(16)     DEFAULT NULL,
    weather         VARCHAR(16)     DEFAULT NULL,
    lng             DECIMAL(10, 7)  DEFAULT NULL,
    lat             DECIMAL(10, 7)  DEFAULT NULL,
    description     VARCHAR(200)    DEFAULT NULL,
    is_private      TINYINT(1)      NOT NULL DEFAULT 0,
    duration        DECIMAL(8, 2)   NOT NULL DEFAULT 0,
    decibel         DECIMAL(6, 2)   NOT NULL DEFAULT 0,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
