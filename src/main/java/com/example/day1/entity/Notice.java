package com.example.day1.entity;

import java.time.LocalDateTime;

/**
 * 平台公告实体，对应数据库 notice 表。
 *
 * <p>仅管理员可发布和删除；发布后向所有正常状态用户广播站内通知。</p>
 */
public class Notice {

    /** 公告列表单次返回上限，避免公告过多拖慢页面 */
    public static final int MAX_PAGE_SIZE = 50;
    /** 站内通知正文最大长度（message.content 为 varchar(1000)） */
    public static final int NOTICE_CONTENT_MAX = 200;

    private Integer id;
    private String title;
    private String content;
    private Integer adminId;
    private LocalDateTime createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
