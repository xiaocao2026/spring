package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.Article;
import com.example.day1.service.ArticleService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.example.day1.kafka.KafkaProducerService;


@RestController
public class ArticleController {
    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired//帮我注入实现类
    private ArticleService articleService;
    /**
     * 从请求中获取当前登录用户的ID
     * JWT 拦截器在校验通过后，会把 userId 和 username 存到 request 属性里
     */
    private Integer getCurrentUserId(HttpServletRequest request) {
        return (Integer) request.getAttribute("userId");
    }

    private String getCurrentUsername(HttpServletRequest request) {
        return (String) request.getAttribute("username");
    }

    // 1. 查询所有文章
    // GET http://localhost:8080/articles
    @GetMapping("/articles")
    public Result<List<Article>> list(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        List<Article> articles=articleService.selectAll(userId);
        return Result.success(articles);
    }
    // 2. 查询单篇文章
    // GET http://localhost:8080/articles/1
    // {id} 是路径变量，比如访问 /articles/3，id 就是 3
    @GetMapping("articles/{id}")
    public Result<Article> getById(@PathVariable Integer id,HttpServletRequest request){
        // @PathVariable 从 URL 路径里取出 {id} 的值
        Integer userId = getCurrentUserId(request);
        Article article= articleService.selectById(id,userId);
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

    // 4. 修改文章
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
    // 5. 删除文章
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
