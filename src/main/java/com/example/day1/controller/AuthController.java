package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.User;
import com.example.day1.service.UserService;
import com.example.day1.entity.LoginRequest;
import com.example.day1.entity.RegisterRequest;
import com.example.day1.utils.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
@RestController
public class AuthController {
    @Autowired
    private UserService userService;
    /**
     * 注册接口
     * POST /register
     * 请求体：{ "username": "xxx", "password": "xxx", "nickname": "xxx" }
     */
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

        return Result.success(data);
    }
}
