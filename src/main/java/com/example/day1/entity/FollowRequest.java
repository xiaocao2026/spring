package com.example.day1.entity;

//关注请求体
public class FollowRequest {
    private Integer followedId;  // 要关注的用户ID

    public Integer getFollowedId() {
        return followedId;
    }

    public void setFollowedId(Integer followedId) {
        this.followedId = followedId;
    }
}
