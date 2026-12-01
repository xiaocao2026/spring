-- =============================================================
-- 公告功能升级脚本（在 权限升级脚本.sql、举报申诉升级脚本.sql 之后执行）
-- 用途：管理员在管理后台发布平台公告，发布后所有正常状态用户收到站内通知。
-- 执行方式：mysql -uroot -p < docs/sql/公告功能升级脚本.sql
-- =============================================================

USE `blog`;

CREATE TABLE IF NOT EXISTS `notice` (
    `id`          INT(11) NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title`       VARCHAR(200) NOT NULL COMMENT '公告标题',
    `content`     TEXT NOT NULL COMMENT '公告正文',
    `admin_id`    INT(11) NOT NULL COMMENT '发布管理员ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (`id`),
    KEY `idx_notice_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台公告';
