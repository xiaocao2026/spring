package com.example.day1.mapper;

import com.example.day1.entity.ArticleLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ArticleLogMapper {
    @Insert("INSERT INTO article_log (article_id, action, title, operator) " +
            "VALUES (#{articleId}, #{action}, #{title}, #{operator})")
    void insert(ArticleLog log);

    @Select("SELECT * FROM article_log ORDER BY create_time DESC LIMIT 50")
    List<ArticleLog> selectRecent();
}
