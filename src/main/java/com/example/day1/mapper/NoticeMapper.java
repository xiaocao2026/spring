package com.example.day1.mapper;

import com.example.day1.entity.Notice;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 平台公告数据访问层，SQL 全部使用 #{} 预编译防止注入。
 */
@Mapper
public interface NoticeMapper {

    @Insert("INSERT INTO notice (title, content, admin_id) VALUES (#{title}, #{content}, #{adminId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notice notice);

    /** 按发布时间倒序，供所有登录用户查看 */
    @Select("SELECT id, title, content, admin_id, create_time FROM notice ORDER BY create_time DESC LIMIT #{limit}")
    List<Notice> findRecent(int limit);

    @Select("SELECT id, title, content, admin_id, create_time FROM notice WHERE id = #{id}")
    Notice findById(Integer id);

    @Delete("DELETE FROM notice WHERE id = #{id}")
    int deleteById(Integer id);

    @Select("SELECT COUNT(*) FROM notice")
    int countAll();
}
