package com.example.day1.controller;
import com.example.day1.common.Result;
import com.example.day1.service.ShareService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 分享接口
 * 支持选择多个好友分享
 */
@RestController
@Tag(name = "分享接口", description = "需登录 JWT；支持批量分享文章。")
public class ShareController {

    @Autowired
    private ShareService shareService;

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        return userId != null ? (Integer) userId : null;
    }

    /**
     * 分享文章给多个好友
     * POST /articles/{articleId}/share
     * 请求体：{ "targetUserIds": [1, 2, 3] }
     */
    @PostMapping("/articles/{articleId}/share")
    public Result<Map<String, Object>> share(@PathVariable Integer articleId,
                                             @RequestBody Map<String, Object> body,
                                             HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        // 获取目标用户ID列表
        Object targetObj = body.get("targetUserIds");
        if (!(targetObj instanceof List)) {
            return Result.error(400, "请选择要分享的好友");
        }

        @SuppressWarnings("unchecked")
        List<Integer> targetUserIds = (List<Integer>) targetObj;
        if (targetUserIds.isEmpty()) {
            return Result.error(400, "请选择要分享的好友");
        }

        ShareService.ShareResult result = shareService.share(articleId, userId, targetUserIds);

        return Result.success(Map.of(
                "successCount", result.getSuccessList().size(),
                "failList", result.getFailList(),
                "message", result.getSuccessList().size() > 0
                        ? "成功分享给" + result.getSuccessList().size() + "位好友"
                        : "分享失败"
        ));
    }
}