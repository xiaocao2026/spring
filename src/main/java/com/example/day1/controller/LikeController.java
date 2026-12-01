package com.example.day1.controller;
import com.example.day1.common.Result;
import com.example.day1.service.LikeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Tag(name = "点赞接口", description = "需登录 JWT；基于事务+唯一索引实现幂等点赞。")
public class LikeController {
    @Autowired
    private LikeService likeService;

    /**
     * 点赞/取消点赞
     * POST /articles/{articleId}/like
     */
    @PostMapping("/articles/{articleId}/like")
    public Result<Map<String, Object>> toggleLike(@PathVariable Integer articleId,
                                                  HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        boolean liked = likeService.toggleLike(articleId, userId);
        return Result.success(Map.of(
                "articleId", articleId,
                "liked", liked,
                "message", liked ? "点赞成功" : "已取消点赞"
        ));
    }

    /**
     * 查询点赞状态
     * GET /articles/{articleId}/like/status
     */
    @GetMapping("/articles/{articleId}/like/status")
    public Result<Map<String, Object>> likeStatus(@PathVariable Integer articleId,
                                                  HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        boolean liked = likeService.isLiked(articleId, userId);
        return Result.success(Map.of(
                "articleId", articleId,
                "liked", liked
        ));
    }
}
