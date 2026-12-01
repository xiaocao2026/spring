package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.Article;
import com.example.day1.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.example.day1.service.ArticleService;
import com.example.day1.kafka.KafkaProducerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文章接口
 */
@RestController
@Tag(name = "文章接口", description = "公开浏览（/public/**、GET /articles/{id}/comments）游客可访问；"
        + "发布/修改/删除/切换可见性需登录 JWT，且仅限自己的文章（按 user_id 隔离）。")
public class ArticleController {
    @Autowired//帮我注入实现类
    private ArticleService articleService;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    /**
     * 从请求中获取当前登录用户的ID
     * JWT 拦截器在校验通过后，会把 userId 和 username 存到 request 属性里
     */

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        return userId != null ? (Integer) userId : null;
    }

    private String getCurrentUsername(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username != null ? (String) username : null;
    }
    /**
     * 手动从请求头解析 token 获取 userId
     * 用于 /public/** 路径（这些路径被拦截器放行，request 中没有 userId）
     */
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
    // ==================== 公开接口（不需要登录） ====================

    /**
     * 首页：查公开文章列表
     * GET /public/articles?page=1&size=10
     */
    @GetMapping("/public/articles")
    public Result<List<Article>> publicArticles(@RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return Result.success(articleService.findPublicArticles(page, size));
    }

    /**
     * 浏览公开文章（浏览量+1）
     *（含私密文章作者本人可看）
     *如果请求带了 Authorization 头，拦截器会解析 userId，私密文章作者可看
     */
    @GetMapping("/public/articles/{id}")
    public Result<Article> viewArticle(@PathVariable Integer id, HttpServletRequest request) {
        // 优先从拦截器写入的属性获取 userId
        Integer userId = getCurrentUserId(request);

        // 如果拦截器没有写入（因为 /public/** 被放行），手动从 token 解析
        if (userId == null) {
            userId = getUserIdFromToken(request);
        }

        System.out.println("=== viewArticle 收到请求：id=" + id + ", userId=" + userId + " ===");

        Article article = articleService.viewArticle(id, userId);
        if (article == null) {
            return Result.error(404, "文章不存在或无权查看");
        }
        return Result.success(article);
    }

    /**
     * 查某用户公开文章
     * GET /public/users/{userId}/articles
     */
    @GetMapping("/public/users/{userId}/articles")
    public Result<List<Article>> userPublicArticles(@PathVariable Integer userId,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        return Result.success(articleService.findPublicArticlesByUserId(userId, page, size));
    }

    /**
     * 搜索公开文章
     * GET /public/search?keyword=xxx
     */
    @GetMapping("/public/search")
    public Result<List<Article>> search(@RequestParam String keyword) {
        return Result.success(articleService.searchPublicArticles(keyword));
    }

    // ==================== 登录用户接口：仅能操作自己的文章 ====================
    // 归属隔离说明：以下接口的 Service / Mapper 层一律带 user_id 条件，
    // 即「用户可以看到和修改自己发布的文章」，越权访问返回 404（不泄露资源是否存在）。
    // 1. 查询当前登录用户的所有文章
    // GET http://localhost:8080/articles
    @GetMapping("/articles")
    public Result<List<Article>> list(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        return Result.success(articleService.findAllByUserId(userId));
    }
    // 2. 查询单篇文章
    // GET http://localhost:8080/articles/1
    // {id} 是路径变量，比如访问 /articles/3，id 就是 3
    @GetMapping("articles/{id}")
    public Result<Article> getById(@PathVariable Integer id,HttpServletRequest request){
        // @PathVariable 从 URL 路径里取出 {id} 的值
        Integer userId = getCurrentUserId(request);
        Article article= articleService.findById(id,userId);
        if(article==null){
            return Result.error(404,"文章不存在");
        }
        return Result.success(article);

    }
    // 3. 新增文章
    // POST http://localhost:8080/articles
    // 请求体：{ "title": "新文章", "content": "内容" }
    @PostMapping("/articles")
    public Result<Integer> add(@RequestBody Article article, HttpServletRequest request){
        // @RequestBody 把请求体里的 JSON 自动转成 Article 对象
        Integer userId = getCurrentUserId(request);
        String username = getCurrentUsername(request);
        Integer newId = articleService.add(article,userId);
        // ：发送消息到 Kafka，通知其他系统有新文章发布
        kafkaProducerService.sendArticleEvent("ARTICLE_CREATED", newId, article.getTitle(), username);
        return Result.success(newId);
    }

    // 4. 修改文章（ArticleService.update 先用 findByIdAndUserId 校验归属，非本人返回 false）
    // PUT http://localhost:8080/articles/1
    // 请求体：{ "title": "修改后的标题", "content": "修改后的内容" }
    @PutMapping("/articles/{id}")
    public Result<String> update(@PathVariable Integer id,@RequestBody Article article, HttpServletRequest request){
        Integer userId = getCurrentUserId(request);
        String username = getCurrentUsername(request);
        article.setId(id);
        boolean success=articleService.update(article,userId);
        if(success){
            // 新增：发送消息到 Kafka，通知其他系统有新文章发布
            kafkaProducerService.sendArticleEvent("ARTICLE_UPDATED", id, article.getTitle(), username);
            return Result.success("修改成功");
        }else{
            return Result.error(404,"修改失败文章不存在");
        }
    }
    /**
     * 切换公开/私密
     * PUT /articles/{id}/status
     * 请求体：{ "status": 1 或 0 }
     */
    @PutMapping("/articles/{id}/status")
    public Result<String> toggleStatus(@PathVariable Integer id,
                                       @RequestBody Map<String, Object> body,
                                       HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        Integer status = body.get("status") != null ?
                Integer.parseInt(body.get("status").toString()) : null;
        if (status == null || (status != 0 && status != 1)) {
            return Result.error(400, "status 参数无效");
        }
        boolean success = articleService.toggleStatus(id, userId, status);
        if (success) {
            return Result.success(status == 1 ? "已设为公开" : "已设为私密");
        }
        return Result.error(404, "文章不存在或无权操作");
    }

    // 5. 删除文章（Mapper 层 SQL 带 AND user_id=#{userId}，越权删不到别人的文章）
    // DELETE http://localhost:8080/articles/1
    @DeleteMapping("/articles/{id}")
    public Result<String> delete(@PathVariable Integer id,HttpServletRequest request){
        Integer userId = getCurrentUserId(request);
        String username = getCurrentUsername(request);
        boolean success=articleService.delete(id,userId);
        if(success){

            kafkaProducerService.sendArticleEvent("ARTICLE_DELETED", id, "已删除", username);
            return Result.success("删除成功");
        }else{
            return Result.error(404,"删除失败，文章不存在");
        }
    }

    @GetMapping("/info")
    public Result<String> info(){
        return Result.success(articleService.getSystemInfo());
    }
}
