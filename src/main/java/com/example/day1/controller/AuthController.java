package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.User;
import com.example.day1.service.UserService;
import com.example.day1.entity.LoginRequest;
import com.example.day1.entity.RegisterRequest;
import com.example.day1.utils.JWTUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
@RestController
@Tag(name = "认证接口", description = "公开接口，游客可访问。注册默认 role=1 普通用户，无法自助提权。")
public class AuthController {
    @Autowired
    private UserService userService;
    /**
     * 注册接口
     * POST /register
     * 请求体：{ "username": "xxx", "password": "xxx", "nickname": "xxx" }
     */
    @Operation(summary = "用户注册", description = "鉴权：游客可访问。注册后 role 固定为 1，防止自助提权。")
    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterRequest request) {
        // 简单参数校验
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            return Result.error(400, "密码至少6位");
        }

        User user = userService.register(
                request.getUsername(),
                request.getPassword(),
                request.getNickname()
        );

        if (user == null) {
            return Result.error(400, "注册失败，用户名可能已存在");
        }
        return Result.success("注册成功");
    }
    /**
     * 登录接口
     * POST /login
     * 请求体：{ "username": "xxx", "password": "xxx" }
     */
    @Operation(summary = "用户登录", description = "鉴权：游客可访问。返回 JWT token、userId、username、nickname、role。role 为登录时实时查库结果，仅用于前端决定登录落点（管理员直达后台），真实权限以后端每次请求实时校验为准。")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        User user = userService.login(request.getUsername(), request.getPassword());

        if (user == null) {
            return Result.error(401, "用户名或密码错误");
        }

        // 登录成功，生成 JWT
        String token = JWTUtil.generateToken(user.getId(), user.getUsername());
        System.out.println("=== 登录成功，生成 token：" + token.substring(0, Math.min(30, token.length())) + "... ===");
        System.out.println("=== userId：" + user.getId() + ", username：" + user.getUsername() + " ===");

        // 把 token 和用户信息一起返回
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        // 角色实时查库结果，仅用于前端决定登录落点；不写入 JWT，权限以服务端实时校验为准
        data.put("role", user.getRole() == null ? 1 : user.getRole());

        return Result.success(data);
    }
}
