package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.Comment;

import com.example.day1.service.CommentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "评论接口", description = "查看评论列表游客可访问；发表/删除评论需登录 JWT，删除仅限本人或文章作者。")
public class CommentController {
    @Autowired
    private CommentService commentService;
//    @Autowired
//    private ArticleService articleService;
    /**
     * 查评论列表（公开，不需要登录）
     */
    @GetMapping("/articles/{articleId}/comments")
    public Result<List<Comment>> getComments(@PathVariable Integer articleId) {
        return Result.success(commentService.getComments(articleId));
    }

    /**
     * 发评论（需要登录）
     */
    @PostMapping("/articles/{articleId}/comments")
    public Result<Integer> addComment(@PathVariable Integer articleId,
                                      @RequestBody Map<String, Object> body,
                                      HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        Integer parentId = body.get("parentId") != null ?
                Integer.parseInt(body.get("parentId").toString()) : null;
        String content = (String) body.get("content");

        if (content == null || content.trim().isEmpty()) {
            return Result.error(400, "评论内容不能为空");
        }
        if (content.length() > 500) {
            return Result.error(400, "评论最长500字");
        }

        Integer commentId = commentService.addComment(articleId, userId, parentId, content);
        return Result.success(commentId);
    }

    /**
     * 删除评论
     * 权限规则：
     * - 文章作者可以删除任意评论
     * - 评论的楼主（顶级评论作者）删除自己的评论，级联删除整个楼
     * - 其他用户只能删除自己的评论
     */
    @DeleteMapping("/comments/{id}")
    public Result<String> deleteComment(@PathVariable Integer id,
                                        HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        boolean success = commentService.deleteComment(id, userId);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error(403, "无权删除该评论");
    }
}
