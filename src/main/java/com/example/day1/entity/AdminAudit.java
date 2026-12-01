package com.example.day1.entity;

import java.time.LocalDateTime;

/**
 * 管理员操作审计实体，对应数据库 admin_audit 表。
 *
 * <p>所有管理动作（改角色、禁用用户、下架文章、删除评论、处理举报）
 * 都必须写入本表，便于事后追溯。与 article_log 的区别：
 * article_log 记录文章业务事件，admin_audit 记录管理员治理动作。</p>
 */
public class AdminAudit {

    private Integer id;
    /** 操作管理员 user_id */
    private Integer adminId;
    /** 操作类型，如 CHANGE_ROLE / DISABLE_USER / TAKE_DOWN_ARTICLE */
    private String action;
    /** 操作目标类型，如 USER / ARTICLE / COMMENT / REPORT */
    private String targetType;
    /** 操作目标 ID */
    private Integer targetId;
    /** 操作详情（JSON 或简述） */
    private String detail;
    private LocalDateTime createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Integer getTargetId() {
        return targetId;
    }

    public void setTargetId(Integer targetId) {
        this.targetId = targetId;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
