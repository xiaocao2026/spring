package com.example.day1.entity;
/**
 * 分享请求体
 */


public class ShareRequest {
    private Integer articleId;
    private Integer sharedToUserId;  // 可为空，空表示复制链接

    public Integer getArticleId() {
        return articleId;
    }

    public void setArticleId(Integer articleId) {
        this.articleId = articleId;
    }

    public Integer getSharedToUserId() {
        return sharedToUserId;
    }

    public void setSharedToUserId(Integer sharedToUserId) {
        this.sharedToUserId = sharedToUserId;
    }
}
