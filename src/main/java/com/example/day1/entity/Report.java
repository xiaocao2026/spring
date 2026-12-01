package com.example.day1.entity;

import java.time.LocalDateTime;

/**
 * 举报实体，对应数据库 report 表。
 *
 * <p>支持对文章和评论两类内容进行举报，由管理员在后台处理。</p>
 */
public class Report {

    /** 待处理 */
    public static final int STATUS_PENDING = 0;
    /** 已处理（维持原状） */
    public static final int STATUS_RESOLVED = 1;
    /** 已处理（内容已下架） */
    public static final int STATUS_TAKEN_DOWN = 2;

    /** 目标类型：文章 */
    public static final String TARGET_ARTICLE = "ARTICLE";
    /** 目标类型：评论 */
    public static final String TARGET_COMMENT = "COMMENT";

    private Integer id;
    /** 举报人 user_id */
    private Integer reporterId;
    /** 被举报用户 user_id */
    private Integer targetUserId;
    /** 目标类型：ARTICLE / COMMENT */
    private String targetType;
    /** 目标 ID（文章 ID 或评论 ID） */
    private Integer targetId;
    /** 举报理由 */
    private String reason;
    /** 处理状态：0待处理 1已处理 2已下架 */
    private Integer status;
    /** 处理结果说明 */
    private String handleResult;
    /** 处理管理员 user_id */
    private Integer handlerId;
    /** 举报人昵称（列表查询时关联带出，非库字段） */
    private String reporterNickname;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getReporterId() {
        return reporterId;
    }

    public void setReporterId(Integer reporterId) {
        this.reporterId = reporterId;
    }

    public Integer getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Integer targetUserId) {
        this.targetUserId = targetUserId;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getHandleResult() {
        return handleResult;
    }

    public void setHandleResult(String handleResult) {
        this.handleResult = handleResult;
    }

    public Integer getHandlerId() {
        return handlerId;
    }

    public void setHandlerId(Integer handlerId) {
        this.handlerId = handlerId;
    }

    public String getReporterNickname() {
        return reporterNickname;
    }

    public void setReporterNickname(String reporterNickname) {
        this.reporterNickname = reporterNickname;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(LocalDateTime handleTime) {
        this.handleTime = handleTime;
    }
}
