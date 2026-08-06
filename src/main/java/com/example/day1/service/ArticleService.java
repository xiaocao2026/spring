package com.example.day1.service;


import com.example.day1.entity.Article;
import com.example.day1.mapper.ArticleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ArticleService {
    @Autowired
    private ArticleMapper articleMapper;

    // RedisTemplate 是操作 Redis 的核心工具类
    // 通过我们在 RedisConfig 里配置的 @Bean 自动注入进来
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    // 缓存 Key 加 userId 前缀，区分不同用户的缓存
    private String listKey(Integer userId) {
        return "blog:article:list:user:" + userId;
    }
    private String detailKey(Integer id) {
        return "blog:article:" + id;
    }

    //查询所有文章的方法1. 先查 Redis 缓存
    //     * 2. 有 → 直接返回（不用查数据库）
    //     * 3. 没有 → 查数据库 → 把结果存到 Redis → 返回
    public List<Article> selectAll(Integer userId) {
        // 第一步：从 Redis 里获取缓存
        String key = listKey(userId);
        List<Article> cached = (List<Article>) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            System.out.println("=== 从Redis缓存获取文章列表（用户" + userId + ") ===");
            return cached;
        }
        // 第二步：缓存没有，查数据库
        System.out.println("=== 从MySQL获取文章列表（用户" + userId + "） ===");
        List<Article> articles = articleMapper.selectAll(userId);
        // 第三步：把数据库查出来的结果存到 Redis，设置60秒过期
        // 过期时间防止缓存一直不更新，也能防止内存被撑爆
        redisTemplate.opsForValue().set(key, articles, 60, TimeUnit.SECONDS);
        return articles;
    }
    //通过id查询单篇文章
    public Article selectById(int id, Integer userId) {

        // 先查缓存
        String key =detailKey(id);
        Article cached = (Article) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            // 缓存命中，也要验证归属
            if (!cached.getUserId().equals(userId)) {
                return null;
            }
            System.out.println("=== 从Redis缓存获取文章详情，ID：" + id + " ===");
            return cached;
        }

        Article article = articleMapper.selectByIdAndUserId(id,userId);
        if (article != null) {
            // 存缓存，60秒过期
            redisTemplate.opsForValue().set(key, article, 60, TimeUnit.SECONDS);
        }
        return article;
    }

    // // 新增文章，返回新增文章的ID
    public Integer add(Article article, Integer userId) {
        article.setUserId(userId);
        articleMapper.insert(article);
        // 清除该用户的列表缓存
        redisTemplate.delete(listKey(userId));
        System.out.println("=== 用户" + userId + "新增文章，已清除列表缓存 ===");
        return article.getId();
    }

    // 修改文章，返回是否修改成功
    public boolean update(Article article,Integer userId) {
        article.setUserId(userId);
        Article exist=articleMapper.selectByIdAndUserId(article.getId(),userId);
        if(exist==null){
            return false;
        }
        articleMapper.update(article);
        // 修改了文章，缓存都过时了，清除列表缓存和详情缓存
        redisTemplate.delete(listKey(userId));
        redisTemplate.delete(detailKey(article.getId()));
        System.out.println("=== 用户" + userId + "修改文章，已清除相关缓存 ===");
        return true;
    }

    //删除文章
    public boolean delete(Integer id, Integer userId) {
        Article exist=articleMapper.selectByIdAndUserId(id,userId);
        if(exist==null){
            return false;
        }
        articleMapper.delete(id,userId);
        // 删除文章后也要清缓存
        redisTemplate.delete(listKey(userId));
        redisTemplate.delete(detailKey(id));
        System.out.println("=== 用户" + userId + "删除文章，已清除相关缓存 ===");

        return true;
    }

    //获取系统信息
    public String getSystemInfo(){
        return "博客系统v1.0,数据库MySQL,状态：运行中";
    }





}
