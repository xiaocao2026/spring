package com.example.day1.service;

import com.example.day1.entity.User;
import com.example.day1.mapper.FollowMapper;
import com.example.day1.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 关注业务逻辑层
 */
@Service
public class FollowService {
    @Autowired
    private FollowMapper followMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 关注
     * @param followerId 关注者ID
     * @param followedId 被关注者ID
     * @return 是否成功
     */
    public boolean follow(Integer followerId, Integer followedId) {
        if (followerId == null || followedId == null || followerId.equals(followedId)) {
            return false;
        }
        followMapper.follow(followerId, followedId);
        return true;
    }
    /**
     * 取消关注
     */
    public boolean unfollow(Integer followerId, Integer followedId) {
        if (followerId == null || followedId == null) {
            return false;
        }
        followMapper.unfollow(followerId, followedId);
        return true;
    }
    /**
     * 是否已关注
     */
    public boolean isFollowing(Integer followerId, Integer followedId) {
        if (followerId == null || followedId == null) {
            return false;
        }
        return followMapper.isFollowing(followerId, followedId);
    }
    /**
     * 是否互相关注
     * 互关 = A 关注 B 且 B 关注 A
     */
    public boolean isMutualFollowing(Integer userIdA, Integer userIdB) {
        if (userIdA == null || userIdB == null) {
            return false;
        }
        return followMapper.isFollowing(userIdA, userIdB)
                && followMapper.isFollowing(userIdB, userIdA);
    }
    /**
     * 关注数
     */

    public int countFollowing(Integer userId) {
        if (userId == null) {
            return 0;
        }
        return followMapper.countFollowing(userId);
    }
    /**
     * 粉丝数
     */
    public int countFollowers(Integer userId) {
        if (userId == null) {
            return 0;
        }
        return followMapper.countFollowers(userId);
    }

    /**
     * 查关注列表
     * 如果目标用户设置了隐藏，则返回空列表
     */
    public List<User> findFollowingList(Integer targetUserId, Integer currentUserId) {
        User target = userMapper.findById(targetUserId);
        if (target == null) {
            return List.of();
        }
        // 如果目标用户隐藏了关注列表，且不是本人查看，则返回空
        if (target.getFollowListVisible() != null && target.getFollowListVisible() == 0) {
            if (currentUserId == null || !currentUserId.equals(targetUserId)) {
                return List.of();
            }
        }
        return followMapper.findFollowingList(targetUserId);
    }

    /**
     * 查粉丝列表
     */
    public List<User> findFollowersList(Integer targetUserId, Integer currentUserId) {
        User target = userMapper.findById(targetUserId);
        if (target == null) {
            return List.of();
        }
        if (target.getFollowListVisible() != null && target.getFollowListVisible() == 0) {
            if (currentUserId == null || !currentUserId.equals(targetUserId)) {
                return List.of();
            }
        }
        return followMapper.findFollowersList(targetUserId);
    }
    /**
     * 查互相关注列表
     */
    public List<User> findMutualList(Integer userId) {
        return followMapper.findMutualList(userId);
    }
}
