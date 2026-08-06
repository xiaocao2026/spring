package com.example.day1.mapper;

import com.example.day1.entity.Article;
import org.apache.ibatis.annotations.*;
import java.util.List;


import java.util.List;
@Mapper//定义方法自动实现
public interface ArticleMapper {
    @Select("SELECT id,user_id,title,content,create_time FROM article where user_id=#{userId}")
    List<Article> selectAll(Integer userId);
    //根据id查询单篇
    // #{id} 是占位符，会被传入的参数 id 替换
    //    // 比如 id=1，执行的 SQL 就是 WHERE id = 1
    @Select("SELECT id,user_id,title,content,create_time FROM article WHERE id=#{id} and user_id=#{userId}")
    Article selectByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);
    // 新增文章
    // @Insert 表示这是 INSERT 语句
    // #{title} 会自动从 article 参数的 title 属性取值
    @Insert("INSERT INTO article(user_id,title,content) VALUES (#{userId},#{title},#{content})")
    // @Options 可以获取自增主键的值，并回填到 article 对象的 id 属性
    @Options(useGeneratedKeys = true,keyProperty = "id")
    void insert(Article article);
    // 修改文章
    // @Update 表示这是 UPDATE 语句
    @Update("UPDATE article SET title =#{title},content=#{content} WHERE id=#{id} AND user_id = #{userId}")
    void update(Article article);

    // 删除文章
    // @Delete 表示这是 DELETE 语句
    @Delete("DELETE FROM article WHERE id=#{id} AND user_id = #{userId}")
    void delete(@Param("id") Integer id, @Param("userId") Integer userId);
}
