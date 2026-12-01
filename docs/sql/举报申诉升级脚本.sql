-- ============================================================
-- 博客系统 · 举报处理闭环升级脚本
-- 目标：管理员下架文章改为「转私密 + 通知作者」，作者可申诉，管理员可复核
-- 兼容：MySQL 8.0+；本脚本与「权限升级脚本.sql」配套，需在后者之后执行
-- 执行前请备份：mysqldump -u root -p blog > blog_backup.sql
-- ============================================================

USE blog;

-- ------------------------------------------------------------
-- 1. article 表：区分「作者主动设为私密」与「管理员违规下架」
--    taken_down=1 的文章只有作者本人可见，且允许作者提交申诉
-- ------------------------------------------------------------
ALTER TABLE article
    ADD COLUMN taken_down TINYINT NOT NULL DEFAULT 0
    COMMENT '是否被管理员下架：0否 1是（与作者主动私密区分）' AFTER status;

-- ------------------------------------------------------------
-- 2. appeal 表：作者对被下架文章发起的申诉
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS appeal (
    id            INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    article_id    INT NOT NULL COMMENT '被下架文章 ID',
    user_id       INT NOT NULL COMMENT '申诉人（文章作者）user_id',
    reason        VARCHAR(500) NOT NULL COMMENT '申诉理由',
    status        TINYINT NOT NULL DEFAULT 0 COMMENT '0待处理 1批准 2驳回',
    handle_result VARCHAR(500) DEFAULT NULL COMMENT '处理结果说明',
    handler_id    INT DEFAULT NULL COMMENT '处理管理员 user_id',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申诉时间',
    handle_time   DATETIME DEFAULT NULL COMMENT '处理时间',
    KEY idx_appeal_status (status),
    KEY idx_appeal_user (user_id),
    KEY idx_appeal_article (article_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章下架申诉表';

-- ------------------------------------------------------------
-- 3. 存量数据：已下架（旧逻辑物理删除）无需迁移，保持现状
-- ------------------------------------------------------------
