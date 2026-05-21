-- =============================================================================
-- 城市声音日记地图 — 数据库 Schema
-- 数据库：MySQL 8.0
-- =============================================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS voicemap DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE voicemap;

-- =============================================================================
-- 1. users 表 — 用户信息
-- =============================================================================
CREATE TABLE users (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    openid          VARCHAR(64)     NOT NULL COMMENT '微信 openid',
    nickname        VARCHAR(20)     NOT NULL DEFAULT '声音旅行者' COMMENT '昵称',
    avatar_url      VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '头像 URL',
    status          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1-正常 0-封禁 -1-注销',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE KEY uk_users_openid (openid),
    INDEX idx_users_status (status),
    INDEX idx_users_created_at (created_at)
) ENGINE=InnoDB COMMENT='用户信息表';

-- =============================================================================
-- 2. sounds 表 — 声音记录（核心表）
-- =============================================================================
CREATE TABLE sounds (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT          NOT NULL COMMENT '发布者 ID',
    lng             DECIMAL(10, 7)  NOT NULL COMMENT '经度',
    lat             DECIMAL(10, 7)  NOT NULL COMMENT '纬度',
    emotion_tag     VARCHAR(16)     NOT NULL COMMENT '情绪标签：happy/calm/sad/energetic/nostalgic',
    weather         VARCHAR(16)     DEFAULT NULL COMMENT '天气：sunny/cloudy/rainy/snowy',
    description     VARCHAR(200)    DEFAULT NULL COMMENT '描述文字',
    audio_url       VARCHAR(512)    NOT NULL COMMENT '音频文件 COS URL',
    waveform_url    VARCHAR(512)    DEFAULT NULL COMMENT '波形数据 JSON URL',
    duration        DECIMAL(8, 2)   NOT NULL DEFAULT 0 COMMENT '时长（秒）',
    decibel         DECIMAL(6, 2)   NOT NULL DEFAULT 0 COMMENT '分贝值',
    is_private      TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否私密：0-公开 1-私密',
    audit_status    VARCHAR(16)     NOT NULL DEFAULT 'pending' COMMENT '审核状态：pending/approved/rejected',
    is_seed         TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否种子数据',
    recorded_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '实际录制时间',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at      DATETIME        DEFAULT NULL COMMENT '软删除标记',

    CONSTRAINT fk_sounds_user FOREIGN KEY (user_id) REFERENCES users (id),

    -- 区域查询索引（经度+纬度联合索引，替代 PostGIS 空间索引）
    INDEX idx_sounds_lng_lat (lng, lat),
    -- 用户维度
    INDEX idx_sounds_user_id (user_id),
    INDEX idx_sounds_user_created (user_id, created_at DESC),
    -- 审核队列
    INDEX idx_sounds_audit_status (audit_status, created_at),
    -- 时间维度（时光机）
    INDEX idx_sounds_recorded_at (recorded_at),
    -- 情绪标签筛选
    INDEX idx_sounds_emotion_tag (emotion_tag),
    -- 复合查询：审核+私密+删除
    INDEX idx_sounds_query (audit_status, is_private, deleted_at)
) ENGINE=InnoDB COMMENT='声音记录表';

-- 常用区域查询 SQL 示例（替代 PostGIS ST_Contains）：
-- SELECT * FROM sounds
-- WHERE lng BETWEEN #{lng1} AND #{lng2}
--   AND lat BETWEEN #{lat1} AND #{lat2}
--   AND audit_status = 'approved'
--   AND is_private = 0
--   AND deleted_at IS NULL
-- ORDER BY recorded_at DESC
-- LIMIT #{size} OFFSET #{offset};

-- =============================================================================
-- 3. postcards 表 — 明信片
-- =============================================================================
CREATE TABLE postcards (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT          NOT NULL COMMENT '生成者 ID',
    sound_id        BIGINT          NOT NULL COMMENT '关联的声音 ID',
    share_code      VARCHAR(32)     NOT NULL COMMENT '分享短码（唯一）',
    image_url       VARCHAR(512)    NOT NULL COMMENT '明信片图片 URL',
    poster_url      VARCHAR(512)    DEFAULT NULL COMMENT '海报图 URL（含二维码）',
    text_content    VARCHAR(100)    DEFAULT NULL COMMENT '寄语文字',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_postcards_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_postcards_sound FOREIGN KEY (sound_id) REFERENCES sounds (id),
    UNIQUE KEY uk_postcards_share_code (share_code),
    INDEX idx_postcards_user_id (user_id, created_at DESC),
    INDEX idx_postcards_sound_id (sound_id)
) ENGINE=InnoDB COMMENT='明信片表';

-- =============================================================================
-- 4. reports 表 — 举报记录
-- =============================================================================
CREATE TABLE reports (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    reporter_id     BIGINT          NOT NULL COMMENT '举报人 ID',
    sound_id        BIGINT          NOT NULL COMMENT '被举报的声音 ID',
    reason          VARCHAR(32)     NOT NULL COMMENT '举报原因：spam/inappropriate/copyright/other',
    description     VARCHAR(500)    DEFAULT NULL COMMENT '补充说明',
    status          VARCHAR(16)     NOT NULL DEFAULT 'pending' COMMENT '处理状态：pending/reviewing/resolved/rejected',
    admin_note      VARCHAR(500)    DEFAULT NULL COMMENT '管理员备注',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reports_reporter FOREIGN KEY (reporter_id) REFERENCES users (id),
    CONSTRAINT fk_reports_sound FOREIGN KEY (sound_id) REFERENCES sounds (id),
    INDEX idx_reports_status (status, created_at),
    INDEX idx_reports_sound_id (sound_id),
    INDEX idx_reports_reporter_id (reporter_id),
    -- 防重复举报
    UNIQUE KEY uk_reports_reporter_sound (reporter_id, sound_id)
) ENGINE=InnoDB COMMENT='举报记录表';

-- =============================================================================
-- 5. drafts 表 — 草稿（服务端备份，主要存在小程序本地）
-- =============================================================================
CREATE TABLE drafts (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT          NOT NULL COMMENT '所属用户 ID',
    audio_url       VARCHAR(512)    NOT NULL COMMENT '音频文件 COS URL',
    emotion_tag     VARCHAR(16)     DEFAULT NULL COMMENT '情绪标签',
    weather         VARCHAR(16)     DEFAULT NULL COMMENT '天气',
    lng             DECIMAL(10, 7)  DEFAULT NULL COMMENT '经度',
    lat             DECIMAL(10, 7)  DEFAULT NULL COMMENT '纬度',
    description     VARCHAR(200)    DEFAULT NULL COMMENT '描述文字',
    is_private      TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否私密',
    duration        DECIMAL(8, 2)   NOT NULL DEFAULT 0 COMMENT '时长（秒）',
    decibel         DECIMAL(6, 2)   NOT NULL DEFAULT 0 COMMENT '分贝值',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_drafts_user FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_drafts_user_id (user_id, created_at DESC)
) ENGINE=InnoDB COMMENT='声音草稿表';

-- =============================================================================
-- 常用查询视图（用普通视图替代 PostgreSQL 视图）
-- =============================================================================
CREATE OR REPLACE VIEW v_public_sounds AS
SELECT
    s.id, s.user_id, u.nickname, u.avatar_url,
    s.lng, s.lat,
    s.emotion_tag, s.weather, s.description,
    s.audio_url, s.waveform_url, s.duration, s.decibel,
    s.is_private, s.recorded_at, s.created_at
FROM sounds s
JOIN users u ON u.id = s.user_id
WHERE s.audit_status = 'approved'
  AND s.is_private = 0
  AND s.deleted_at IS NULL;
