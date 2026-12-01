package com.example.day1.entity;

import java.time.LocalDateTime;
/**
 * 文章实体类
 * 对应数据库 article 表
 */

//类和数据库一一对应
public class Article {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private Integer status;        // 1=公开 0=仅自己可见
    /** 是否被管理员下架：0=否 1=是；与作者主动设为私密区分，下架文章允许申诉 */
    private Integer takenDown;
    private Integer viewCount;     // 浏览量
    private Integer likeCount;     // 点赞数
    private Integer commentCount;  // 评论数
    private LocalDateTime createTime;
    private Integer shareCount;      // 新增：分享数

    private String authorName;  // 新增：作者昵称
    private String authorAvatar;    // 作者头像

    public String getAuthorAvatar() {
        return authorAvatar;
    }

    public void setAuthorAvatar(String authorAvatar) {
        this.authorAvatar = authorAvatar;
    }

    public Integer getShareCount() {
        return shareCount;
    }

    public void setShareCount(Integer shareCount) {
        this.shareCount = shareCount;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getTakenDown() {
        return takenDown;
    }

    public void setTakenDown(Integer takenDown) {
        this.takenDown = takenDown;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
