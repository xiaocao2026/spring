package com.example.day1.entity;
//请求体
public class CommentRequest {
    private Integer parentId;   // 回复哪条评论，null表示发顶级评论
    private String content;

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
