package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.Appeal;
import com.example.day1.service.AppealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 用户申诉接口（需登录）。
 *
 * <p>路径 /api/appeals/** 不在游客放行清单，未登录由 JwtInterceptor 返回 401。</p>
 */
@RestController
@Tag(name = "申诉接口", description = "需登录（JWT）。仅被管理员下架文章的作者本人可提交申诉；同一文章同时只允许一条待处理申诉。")
@SecurityRequirement(name = "UserToken")
public class AppealController {

    @Autowired
    private AppealService appealService;

    /**
     * POST /api/appeals
     * body: {"articleId": 123, "reason": "内容合法，请求恢复"}
     */
    @Operation(summary = "提交申诉", description = "鉴权：需登录且为文章作者。仅 taken_down=1 的文章可申诉；重复待处理申诉返回 400。")
    @PostMapping("/api/appeals")
    public Result<String> submit(@RequestBody Map<String, Object> body,
                                 HttpServletRequest request) {
        Object userIdAttr = request.getAttribute("userId");
        if (!(userIdAttr instanceof Integer)) {
            return Result.error(401, "请先登录");
        }
        Object articleIdValue = body.get("articleId");
        Object reasonValue = body.get("reason");
        if (articleIdValue == null || reasonValue == null) {
            return Result.error(400, "参数不完整");
        }
        Integer articleId;
        try {
            articleId = Integer.valueOf(articleIdValue.toString());
        } catch (NumberFormatException e) {
            return Result.error(400, "articleId 必须是数字");
        }
        boolean ok = appealService.submit((Integer) userIdAttr, articleId, reasonValue.toString());
        if (!ok) {
            return Result.error(400, "申诉失败：文章未被下架、非作者本人、理由非法或已有待处理申诉");
        }
        return Result.success("申诉已提交，管理员会尽快复核");
    }

    /** GET /api/appeals/mine 查看我提交的申诉记录 */
    @Operation(summary = "查看我的申诉", description = "鉴权：需登录。仅返回当前用户的申诉记录。")
    @GetMapping("/api/appeals/mine")
    public Result<List<Appeal>> mine(HttpServletRequest request) {
        Object userIdAttr = request.getAttribute("userId");
        if (!(userIdAttr instanceof Integer)) {
            return Result.error(401, "请先登录");
        }
        return Result.success(appealService.findByUserId((Integer) userIdAttr));
    }
}
