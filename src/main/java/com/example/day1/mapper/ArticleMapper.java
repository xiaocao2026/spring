package com.example.day1.mapper;

import com.example.day1.entity.Article;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 文章数据访问层
 * 所有 SQL 使用 #{} 预编译防止 SQL 注入
 */
import java.util.List;
@Mapper//定义方法自动实现
public interface ArticleMapper {
    // ========== 查询当前用户所有文章 ==========

    @Select("SELECT a.id, a.user_id, a.title, a.content, a.status, a.view_count, a.like_count, a.comment_count, a.share_count, a.create_time, " +
            "u.nickname AS author_name, u.avatar AS author_avatar " +
            "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
            "WHERE a.user_id = #{userId} ORDER BY a.create_time DESC")
    List<Article> findAllByUserId(Integer userId);

    // ========== 查询单篇（带用户校验） ==========

    @Select("SELECT a.id, a.user_id, a.title, a.content, a.status, a.view_count, a.like_count, a.comment_count, a.share_count, a.create_time, " +
            "u.nickname AS author_name, u.avatar AS author_avatar " +
            "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
            "WHERE a.id = #{id} AND a.user_id = #{userId}")
    Article findByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);

    // ========== 新增文章 ==========

    @Insert("INSERT INTO article (user_id, title, content, status) VALUES (#{userId}, #{title}, #{content}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Article article);

    // ========== 修改文章 ==========

    @Update("UPDATE article SET title = #{title}, content = #{content}, status = #{status} WHERE id = #{id} AND user_id = #{userId}")
    void update(Article article);

    // ========== 删除文章 ==========

    @Delete("DELETE FROM article WHERE id = #{id} AND user_id = #{userId}")
    void delete(@Param("id") Integer id, @Param("userId") Integer userId);

    // ========== 公开文章列表（关联用户表拿作者昵称） ==========

    @Select("SELECT a.id, a.user_id, a.title, a.content, a.status, a.view_count, a.like_count, a.comment_count, a.share_count, a.create_time, " +
            "u.nickname AS author_name, u.avatar AS author_avatar " +
            "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
            "WHERE a.status = 1 ORDER BY a.create_time DESC LIMIT #{offset}, #{size}")
    List<Article> findPublicArticles(@Param("offset") int offset, @Param("size") int size);
    // ========== 某用户公开文章 ==========

    @Select("SELECT a.id, a.user_id, a.title, a.content, a.status, a.view_count, a.like_count, a.comment_count, a.share_count, a.create_time, " +
            "u.nickname AS author_name, u.avatar AS author_avatar " +
            "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
            "WHERE a.user_id = #{userId} AND a.status = 1 ORDER BY a.create_time DESC LIMIT #{offset}, #{size}")
    List<Article> findPublicArticlesByUserId(@Param("userId") Integer userId,
                                             @Param("offset") int offset,
                                             @Param("size") int size);

    // ========== 按ID查询（不做归属校验） ==========

    @Select("SELECT a.id, a.user_id, a.title, a.content, a.status, a.view_count, a.like_count, a.comment_count, a.share_count, a.create_time, " +
            "u.nickname AS author_name, u.avatar AS author_avatar " +
            "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
            "WHERE a.id = #{id}")
    Article findById(Integer id);


    // ========== 搜索公开文章 ==========

    @Select("SELECT a.id, a.user_id, a.title, a.content, a.status, a.view_count, a.like_count, a.comment_count, a.share_count, a.create_time, " +
            "u.nickname AS author_name, u.avatar AS author_avatar " +
            "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
            "WHERE a.status = 1 AND a.title LIKE CONCAT('%', #{keyword}, '%') ORDER BY a.create_time DESC LIMIT 20")
    List<Article> searchPublicArticles(String keyword);

    // ========== 切换公开/私密 ==========

    @Update("UPDATE article SET status = #{status} WHERE id = #{id} AND user_id = #{userId}")
    void updateStatus(@Param("id") Integer id, @Param("userId") Integer userId, @Param("status") Integer status);

    // ========== 浏览量递增（原子操作） ==========

    @Update("UPDATE article SET view_count = view_count + #{count} WHERE id = #{id}")
    void incrementViewCount(@Param("id") Integer id, @Param("count") Long count);

    // ========== 点赞数递增 ==========

    @Update("UPDATE article SET like_count = like_count + 1 WHERE id = #{id}")
    void incrementLikeCount(Integer id);

    // ========== 点赞数递减 ==========

    @Update("UPDATE article SET like_count = like_count - 1 WHERE id = #{id}")
    void decrementLikeCount(Integer id);

    // ========== 评论数递增 ==========

    @Update("UPDATE article SET comment_count = comment_count + 1 WHERE id = #{id}")
    void incrementCommentCount(Integer id);

    // ========== 评论数递减 ==========

    @Update("UPDATE article SET comment_count = comment_count - 1 WHERE id = #{id}")
    void decrementCommentCount(Integer id);
    //分享
    @Update("UPDATE article SET share_count = share_count + 1 WHERE id = #{id}")
    void incrementShareCount(Integer id);
    //agent只读
    @Select("SELECT COUNT(*) FROM article")
    int countAllArticles();

    @Select("SELECT COUNT(*) FROM article WHERE status = 1")
    int countPublicArticles();

    @Select("SELECT COUNT(*) FROM article WHERE DATE(create_time) = CURDATE()")
    int countTodayArticles();

    @Select("SELECT COUNT(*) FROM comment")
    int countTotalComments();
}