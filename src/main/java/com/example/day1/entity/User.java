package com.example.day1.entity;
import java.time.LocalDateTime;
/**
 * 用户实体类
 * 对应数据库 user 表
 */
public class User {
    private Integer id;
    private String username;
    private String password;   // 存的是加密后的密码
    private String nickname;
    private String avatar;
    private Integer role;          // 1=普通用户 3=管理员（游客=0 不入库；原"2=作者"已废弃）
    private Integer status;        // 1=正常 0=禁用
    private Integer followListVisible;    // 1=公开关注粉丝列表 0=隐藏
    private LocalDateTime createTime;

    public Integer getFollowListVisible() {
        return followListVisible;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public void setFollowListVisible(Integer followListVisible) {
        this.followListVisible = followListVisible;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
