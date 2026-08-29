package com.example.day1.service;


import com.example.day1.entity.Article;
import com.example.day1.mapper.ArticleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.concurrent.ExecutorService;
import java.util.List;
import java.util.concurrent.TimeUnit;
/**
 * 文章业务逻辑层
 * 处理缓存、浏览量、点赞和评论计数
 */
@Service
public class ArticleService {
    @Autowired
    private ArticleMapper articleMapper;

    // RedisTemplate 是操作 Redis 的核心工具类
    // 通过我们在 RedisConfig 里配置的 @Bean 自动注入进来
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    // 线程池：异步刷新浏览量，不打满数据库
    @Autowired
    @Qualifier("viewCountExecutor")
    private ExecutorService viewCountExecutor;

    // ===== Redis Key 辅助方法 =====
    /**
     * 按用户ID生成文章列表缓存Key
     */
    private String listKey(Integer userId) {
        return "blog:article:list:user:" + userId;
    }
    /**
     * 按文章ID生成文章详情缓存Key
     */
    private String detailKey(Integer id) {
        return "blog:article:" + id;
    }

    /**
     * 查询当前用户的所有文章（带缓存）
     */
    public List<Article> findAllByUserId(Integer userId) {
        String key = listKey(userId);
        List<Article> cached = (List<Article>) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached;
        }
        List<Article> articles = articleMapper.findAllByUserId(userId);
        redisTemplate.opsForValue().set(key, articles, 60, TimeUnit.SECONDS);
        return articles;
    }

    /**
     * 查询单篇文章（带用户校验）
     */
    public Article findById(Integer id, Integer userId) {
        Article article = articleMapper.findByIdAndUserId(id, userId);
        return article;
    }

    /**
     * 新增文章
     */
    public Integer add(Article article, Integer userId) {
        article.setUserId(userId);
        if (article.getStatus() == null) {
            article.setStatus(1);  // 默认公开
        }
        articleMapper.insert(article);
        redisTemplate.delete(listKey(userId));
        return article.getId();
    }

    /**
     * 修改文章（带用户校验）
     */
    public boolean update(Article article, Integer userId) {
        Article exist = articleMapper.findByIdAndUserId(article.getId(), userId);
        if (exist == null) {
            return false;
        }
        article.setUserId(userId);
        articleMapper.update(article);
        redisTemplate.delete(listKey(userId));
        redisTemplate.delete(detailKey(article.getId()));
        return true;
    }

    /**
     * 删除文章（带用户校验）
     */
    public boolean delete(Integer id, Integer userId) {
        Article exist = articleMapper.findByIdAndUserId(id, userId);
        if (exist == null) {
            return false;
        }
        articleMapper.delete(id, userId);
        redisTemplate.delete(listKey(userId));
        redisTemplate.delete(detailKey(id));
        return true;
    }

    // ==================== 新增：公开浏览方法 ====================

    /**
     * 首页：查公开文章列表（分页）
     */
    public List<Article> findPublicArticles(int page, int size) {
        int offset = (page - 1) * size;
        return articleMapper.findPublicArticles(offset, size);
    }

    /**
     * 查某用户公开文章
     */
    public List<Article> findPublicArticlesByUserId(Integer userId, int page, int size) {
        int offset = (page - 1) * size;
        return articleMapper.findPublicArticlesByUserId(userId, offset, size);
    }

    /**
     * 浏览文章
     * 私密文章只有作者本人可以查看
     * 修复：空值保护
     */
    public Article viewArticle(Integer id, Integer currentUserId) {
        Article article = articleMapper.findById(id);
        if (article == null) {
            return null;
        }

        // ===== 修复：私密文章校验 =====
        // 数据库 status 可能为 null，所以先做空值处理
        int status = article.getStatus() == null ? 1 : article.getStatus();
        if (status == 0) {
            // 私密文章：只有作者本人可看
            if (currentUserId == null || !article.getUserId().equals(currentUserId)) {
                System.out.println("=== 私密文章被拒绝：文章ID=" + id +
                        ", 当前用户=" + currentUserId + ", 作者=" + article.getUserId() + " ===");
                return null;
            }
            System.out.println("=== 私密文章作者本人可看：文章ID=" + id +
                    ", 当前用户=" + currentUserId + " ===");
        }

        // 浏览量处理（Redis 原子自增 + 异步刷库）
        String viewKey = "blog:view:count:" + id;
        Long viewCount = redisTemplate.opsForValue().increment(viewKey);

        if (viewCount != null && viewCount % 10 == 0) {
            viewCountExecutor.submit(() -> {
                try {
                    articleMapper.incrementViewCount(id, 10L);
                    redisTemplate.opsForValue().decrement(viewKey, 10L);
                } catch (Exception e) {
                    System.err.println("异步刷新浏览量失败：" + e.getMessage());
                }
            });
        }

        int baseViewCount = article.getViewCount() == null ? 0 : article.getViewCount();
        int redisPending = viewCount == null ? 0 : viewCount.intValue();
        article.setViewCount(baseViewCount + redisPending);
        return article;
    }








    /**
     * 搜索公开文章
     */
    public List<Article> searchPublicArticles(String keyword) {
        return articleMapper.searchPublicArticles(keyword);
    }

    // ========== 切换公开/私密 ==========

    public boolean toggleStatus(Integer id, Integer userId, Integer status) {
        Article exist = articleMapper.findByIdAndUserId(id, userId);
        if (exist == null) {
            return false;
        }
        articleMapper.updateStatus(id, userId, status);
        redisTemplate.delete(listKey(userId));
        redisTemplate.delete(detailKey(id));
        return true;
    }
    // ========== 计数操作（供点赞和评论服务调用） ==========

    public void incrementLikeCount(Integer articleId) {
        articleMapper.incrementLikeCount(articleId);
    }

    public void decrementLikeCount(Integer articleId) {
        articleMapper.decrementLikeCount(articleId);
    }

    public void incrementCommentCount(Integer articleId) {
        articleMapper.incrementCommentCount(articleId);
    }

    public void decrementCommentCount(Integer articleId) {
        articleMapper.decrementCommentCount(articleId);
    }
    public void incrementShareCount(Integer articleId) {
        articleMapper.incrementShareCount(articleId);
    }

    public String getSystemInfo() {
        return "博客系统 v1.1，公开浏览+评论+点赞+关注+私信+私密切换，状态：运行中";
    }

}
