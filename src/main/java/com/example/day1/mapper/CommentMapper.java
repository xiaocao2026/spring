package com.example.day1.mapper;

import com.example.day1.entity.Comment;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CommentMapper {
    @Select("SELECT c.id, c.article_id, c.user_id, c.parent_id, c.content, c.like_count, c.create_time, " +
            "u.nickname AS username, u.avatar AS avatar " +
            "FROM comment c LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.article_id = #{articleId} AND c.parent_id IS NULL ORDER BY c.create_time ASC")
    List<Comment> findTopLevelComments(Integer articleId);

    @Select("SELECT c.id, c.article_id, c.user_id, c.parent_id, c.content, c.like_count, c.create_time, " +
            "u.nickname AS username, u.avatar AS avatar " +
            "FROM comment c LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.parent_id = #{parentId} ORDER BY c.create_time ASC")
    List<Comment> findReplies(Integer parentId);

    @Insert("INSERT INTO comment (article_id, user_id, parent_id, content) VALUES (#{articleId}, #{userId}, #{parentId}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Comment comment);

    @Select("SELECT * FROM comment WHERE id = #{id}")
    Comment findById(Integer id);

    @Delete("DELETE FROM comment WHERE id = #{id} OR parent_id = #{id}")
    void deleteWithReplies(Integer id);
}
