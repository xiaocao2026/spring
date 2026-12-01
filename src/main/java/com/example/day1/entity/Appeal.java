package com.example.day1.entity;

import java.time.LocalDateTime;

/**
 * 文章下架申诉实体，对应数据库 appeal 表。
 *
 * <p>管理员下架文章后，文章转为私密并打上 taken_down 标记；
 * 作者可在文章详情页提交申诉，管理员复核后可批准（恢复公开）或驳回。</p>
 */
public class Appeal {

    /** 待处理 */
    public static final int STATUS_PENDING = 0;
    /** 已批准，文章恢复公开 */
    public static final int STATUS_APPROVED = 1;
    /** 已驳回，维持下架 */
    public static final int STATUS_REJECTED = 2;

    /** 申诉理由最大长度，与数据库 VARCHAR(500) 保持一致 */
    public static final int MAX_REASON_LENGTH = 500;

    private Integer id;
    /** 被下架文章 ID */
    private Integer articleId;
    /** 申诉人（文章作者）user_id */
    private Integer userId;
    /** 申诉理由 */
    private String reason;
    /** 处理状态：0待处理 1批准 2驳回 */
    private Integer status;
    /** 处理结果说明 */
    private String handleResult;
    /** 处理管理员 user_id */
    private Integer handlerId;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
    /** 列表查询关联带出，非库字段 */
    private String userNickname;
    /** 列表查询关联带出，非库字段 */
    private String articleTitle;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getArticleId() {
        return articleId;
    }

    public void setArticleId(Integer articleId) {
        this.articleId = articleId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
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

    public String getUserNickname() {
        return userNickname;
    }

    public void setUserNickname(String userNickname) {
        this.userNickname = userNickname;
    }

    public String getArticleTitle() {
        return articleTitle;
    }

    public void setArticleTitle(String articleTitle) {
        this.articleTitle = articleTitle;
    }
}
