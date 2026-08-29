package com.example.day1.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.*;
/**
 * 分享数据访问层
 */
@Mapper
public interface ShareMapper {
    @Insert("INSERT INTO article_share (article_id, user_id, shared_to_user_id) VALUES (#{articleId}, #{userId}, #{sharedToUserId})")
    void insert(@Param("articleId") Integer articleId,
                @Param("userId") Integer userId,
                @Param("sharedToUserId") Integer sharedToUserId);

    @Select("SELECT COUNT(*) FROM article_share WHERE article_id = #{articleId}")
    int countByArticleId(Integer articleId);
}
