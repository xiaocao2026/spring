package com.example.day1.controller;


import com.example.day1.common.Result;
import com.example.day1.entity.User;
import com.example.day1.service.FollowService;
import com.example.day1.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
/**
 * 关注接口
 * 提供关注、取关、关注列表、粉丝列表、互关状态查询
 */
@RestController
@Tag(name = "关注接口", description = "关注/取关需登录 JWT；关注状态、粉丝/关注列表游客可访问（受用户隐私设置约束）。")
public class FollowController {
    @Autowired
    private FollowService followService;

    /**
     * 从拦截器或请求头获取当前用户ID
     */
    private Integer getCurrentUserId(HttpServletRequest request) {
        // 优先从拦截器写入的属性获取
        Object userId = request.getAttribute("userId");
        if (userId != null) {
            return (Integer) userId;
        }
        // 如果拦截器未执行（路径被放行），手动从 token 解析
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Claims claims = JWTUtil.parseToken(token);
            if (claims != null) {
                return JWTUtil.getUserId(claims);
            }
        }
        return null;
    }

    /**
     * 关注
     */
    @PostMapping("/users/{followedId}/follow")
    public Result<String> follow(@PathVariable Integer followedId,
                                 HttpServletRequest request) {
        Integer followerId = getCurrentUserId(request);
        if (followerId == null) {
            return Result.error(401, "请先登录");
        }
        boolean success = followService.follow(followerId, followedId);
        return success ? Result.success("关注成功") : Result.error(400, "不能关注自己");
    }

    /**
     * 取消关注
     */
    @DeleteMapping("/users/{followedId}/follow")
    public Result<String> unfollow(@PathVariable Integer followedId,
                                   HttpServletRequest request) {
        Integer followerId = getCurrentUserId(request);
        if (followerId == null) {
            return Result.error(401, "请先登录");
        }
        followService.unfollow(followerId, followedId);
        return Result.success("已取消关注");
    }

    /**
     * 查关注状态
     * 返回 isFollowing、isMutual
     */
    @GetMapping("/users/{userId}/follow-status")
    public Result<Map<String, Object>> followStatus(@PathVariable Integer userId,
                                                    HttpServletRequest request) {
        Integer currentUserId = getCurrentUserId(request);
        boolean isFollowing = followService.isFollowing(currentUserId, userId);
        boolean isMutual = followService.isMutualFollowing(currentUserId, userId);
        return Result.success(Map.of(
                "isFollowing", isFollowing,
                "isMutual", isMutual
        ));
    }

    /**
     * 查关注列表
     */
    @GetMapping("/users/{userId}/following")
    public Result<List<User>> following(@PathVariable Integer userId,
                                        HttpServletRequest request) {
        Integer currentUserId = getCurrentUserId(request);
        return Result.success(followService.findFollowingList(userId, currentUserId));
    }

    /**
     * 查粉丝列表
     */
    @GetMapping("/users/{userId}/followers")
    public Result<List<User>> followers(@PathVariable Integer userId,
                                        HttpServletRequest request) {
        Integer currentUserId = getCurrentUserId(request);
        return Result.success(followService.findFollowersList(userId, currentUserId));
    }
    /**
     * 查互相关注列表
     * GET /users/{userId}/mutual
     */
    @GetMapping("/users/{userId}/mutual")
    public Result<List<User>> mutual(@PathVariable Integer userId) {
        return Result.success(followService.findMutualList(userId));
    }
    /**
     * 关注统计
     */
    @GetMapping("/users/{userId}/follow-stats")
    public Result<Map<String, Object>> followStats(@PathVariable Integer userId) {
        return Result.success(Map.of(
                "following", followService.countFollowing(userId),
                "followers", followService.countFollowers(userId)
        ));
    }
}
