package com.example.day1.controller;
import com.example.day1.common.Result;
import com.example.day1.entity.User;
import com.example.day1.service.FollowService;
import com.example.day1.service.UserService;
import com.example.day1.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
/**
 * 用户公开主页接口
 * 返回用户基本信息 + 关注/粉丝统计
 * 此接口为公开接口，任何人都可访
 */
@RestController
@Tag(name = "用户接口", description = "GET /users/{id} 公开主页游客可访问；改头像/昵称/密码、注销账号需登录 JWT。")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private FollowService followService;
    private Integer getUserIdFromToken(HttpServletRequest request) {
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
     * 查询用户公开信息
     * GET /users/{id}
     * 公开接口，返回用户昵称、角色、注册时间等
     */
    /**
     * 查询用户公开信息
     * GET /users/{id}
     * 返回：id、username、nickname、role、createTime、following、followers
     */
    @GetMapping("/users/{id}")
    public Result<Map<String, Object>> getUserProfile(@PathVariable Integer id) {
        User user = userService.findPublicProfile(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole() == null ? 1 : user.getRole());
        data.put("avatar", user.getAvatar() == null ? "" : user.getAvatar());
        data.put("createTime", user.getCreateTime() == null ? "" : user.getCreateTime().toString());
        data.put("following", followService.countFollowing(id));
        data.put("followers", followService.countFollowers(id));
        return Result.success(data);
    }
    /**
     * 更新头像
     * PUT /users/avatar
     * 请求体：{ "avatar": "base64或URL" }
     */
    @PutMapping("/users/avatar")
    public Result<String> updateAvatar(@RequestBody Map<String, Object> body,
                                       HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        String avatar = (String) body.get("avatar");
        if (avatar == null) {
            return Result.error(400, "头像数据不能为空");
        }
        userService.updateAvatar(userId, avatar);
        return Result.success("头像更新成功");
    }

    /**
     * 更新昵称
     * PUT /users/nickname
     * 请求体：{ "nickname": "新昵称" }
     */
    @PutMapping("/users/nickname")
    public Result<String> updateNickname(@RequestBody Map<String, Object> body,
                                         HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        String nickname = (String) body.get("nickname");
        if (nickname == null || nickname.trim().isEmpty()) {
            return Result.error(400, "昵称不能为空");
        }
        userService.updateNickname(userId, nickname);
        return Result.success("昵称更新成功");
    }

    /**
     * 修改密码
     * PUT /users/password
     * 请求体：{ "oldPassword": "旧密码", "newPassword": "新密码" }
     */
    @PutMapping("/users/password")
    public Result<String> updatePassword(@RequestBody Map<String, Object> body,
                                         HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        String oldPassword = (String) body.get("oldPassword");
        String newPassword = (String) body.get("newPassword");
        if (oldPassword == null || newPassword == null || newPassword.length() < 6) {
            return Result.error(400, "参数不完整或新密码太短");
        }
        boolean success = userService.updatePassword(userId, oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        }
        return Result.error(400, "旧密码错误");
    }

    /**
     * 注销账号
     * DELETE /users/account
     */
    @DeleteMapping("/users/account")
    public Result<String> deleteAccount(HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        userService.deleteAccount(userId);
        return Result.success("账号已注销");
    }
}
