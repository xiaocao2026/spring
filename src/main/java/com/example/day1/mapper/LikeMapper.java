package com.example.day1.mapper;

import org.apache.ibatis.annotations.*;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LikeMapper {
    // 检查是否已点赞
    @Select("SELECT COUNT(*) > 0 FROM article_like WHERE article_id = #{articleId} AND user_id = #{userId}")
    boolean exists(@Param("articleId") Integer articleId, @Param("userId") Integer userId);

    // 插入点赞记录（INSERT IGNORE 依赖唯一索引防重复）
    @Insert("INSERT IGNORE INTO article_like (article_id, user_id) VALUES (#{articleId}, #{userId})")
    void insertIgnore(@Param("articleId") Integer articleId, @Param("userId") Integer userId);

    // 取消点赞
    @Delete("DELETE FROM article_like WHERE article_id = #{articleId} AND user_id = #{userId}")
    void delete(@Param("articleId") Integer articleId, @Param("userId") Integer userId);
}
