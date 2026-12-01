-- ============================================================
-- 博客系统 · 三级角色与管理员治理能力升级脚本
-- 执行前请备份数据库：mysqldump -u root -p blog > blog_backup.sql
-- 兼容：MySQL 8.0+
-- ============================================================

USE blog;

-- ------------------------------------------------------------
-- 1. user 表：新增账号状态字段（禁用用户后 token 立即失效）
-- ------------------------------------------------------------
ALTER TABLE user
    ADD COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：1正常 0禁用' AFTER role;

-- 存量数据默认都是正常状态，无需额外 UPDATE
CREATE INDEX idx_user_role ON user(role);
CREATE INDEX idx_user_status ON user(status);

-- ------------------------------------------------------------
-- 2. report 表：用户举报
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS report (
    id              INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    reporter_id     INT NOT NULL COMMENT '举报人 user_id',
    target_user_id  INT NOT NULL COMMENT '被举报用户 user_id',
    target_type     VARCHAR(16) NOT NULL COMMENT '目标类型：ARTICLE / COMMENT',
    target_id       INT NOT NULL COMMENT '目标 ID',
    reason          VARCHAR(500) NOT NULL COMMENT '举报理由',
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0待处理 1已处理(维持) 2已处理(下架)',
    handle_result   VARCHAR(500) DEFAULT NULL COMMENT '处理结果说明',
    handler_id      INT DEFAULT NULL COMMENT '处理管理员 user_id',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
    handle_time     DATETIME DEFAULT NULL COMMENT '处理时间',
    -- 防重复举报：同一用户对同一目标只能举报一次
    UNIQUE KEY uk_reporter_target (reporter_id, target_type, target_id),
    KEY idx_report_status (status),
    KEY idx_report_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户举报表';

-- ------------------------------------------------------------
-- 3. admin_audit 表：管理员操作审计
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admin_audit (
    id           INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    admin_id     INT NOT NULL COMMENT '操作管理员 user_id',
    action       VARCHAR(32) NOT NULL COMMENT '操作类型',
    target_type  VARCHAR(16) DEFAULT NULL COMMENT '目标类型：USER/ARTICLE/COMMENT/REPORT',
    target_id    INT DEFAULT NULL COMMENT '目标 ID',
    detail       VARCHAR(500) DEFAULT NULL COMMENT '操作详情',
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    KEY idx_audit_admin (admin_id),
    KEY idx_audit_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员操作审计表';

-- ------------------------------------------------------------
-- 4. 初始化第一个管理员（把 username 换成你自己的账号）
-- ------------------------------------------------------------
-- 密码哈希用 BCrypt 生成，示例哈希对应明文 "Admin@123"：
-- UPDATE user SET role = 3, status = 1 WHERE username = 'admin';
-- 若还没有 admin 账号，先通过 /register 注册，再执行上面的 UPDATE。
-- ⚠️ 生产环境首次登录后立即修改密码，且不要把明文密码写进任何脚本。
