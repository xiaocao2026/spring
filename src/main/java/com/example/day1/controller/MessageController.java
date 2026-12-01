package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.Message;
import com.example.day1.service.MessageService;
import com.example.day1.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 私信接口
 */
@RestController
@Tag(name = "私信接口", description = "需登录 JWT；未互关用户最多 3 条未回复私信（防骚扰）。")
public class MessageController {
    @Autowired
    private MessageService messageService;

    /**
     * 从请求头解析 token 获取 userId
     */
    private Integer getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            Claims claims = JWTUtil.parseToken(authHeader.substring(7));
            if (claims != null) {
                return JWTUtil.getUserId(claims);
            }
        }
        return null;
    }

    /**
     * 发送私信
     */
    @PostMapping("/messages")
    public Result<String> send(@RequestBody Map<String, Object> body,
                               HttpServletRequest request) {
        Integer senderId = getUserIdFromToken(request);
        if (senderId == null) {
            return Result.error(401, "请先登录");
        }
        Integer receiverId = body.get("receiverId") != null ?
                Integer.parseInt(body.get("receiverId").toString()) : null;
        String content = (String) body.get("content");
        if (receiverId == null || content == null || content.trim().isEmpty()) {
            return Result.error(400, "参数不完整");
        }

        String result = messageService.send(senderId, receiverId, content);
        if ("发送成功".equals(result)) {
            messageService.markReplied(senderId, receiverId);
            return Result.success(result);
        }
        return Result.error(400, result);
    }

    /**
     * 获取与某人的完整对话记录
     */
    @GetMapping("/messages/conversation")
    public Result<List<Message>> conversation(@RequestParam Integer otherUserId,
                                              HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        return Result.success(messageService.findConversation(userId, otherUserId));
    }

    /**
     * 标记与某人的所有消息为已读
     * PUT /messages/read-all?otherUserId=xxx
     * 打开聊天窗口时调用，清除未读角标
     */
    @PutMapping("/messages/read-all")
    public Result<String> markAllRead(@RequestParam Integer otherUserId,
                                      HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        messageService.markAllRead(userId, otherUserId);
        return Result.success("已标记为已读");
    }

    @GetMapping("/messages/received")
    public Result<List<Message>> received(HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) return Result.error(401, "请先登录");
        return Result.success(messageService.findReceived(userId));
    }

    @GetMapping("/messages/sent")
    public Result<List<Message>> sent(HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) return Result.error(401, "请先登录");
        return Result.success(messageService.findSent(userId));
    }

    @PutMapping("/messages/{id}/read")
    public Result<String> markRead(@PathVariable Integer id,
                                   HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) return Result.error(401, "请先登录");
        messageService.markRead(id, userId);
        return Result.success("已标记为已读");
    }
}
