package com.example.day1.mapper;

import com.example.day1.entity.Appeal;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 文章下架申诉数据访问层。
 *
 * <p>所有 SQL 使用 #{} 预编译，防止 SQL 注入。</p>
 */
@Mapper
public interface AppealMapper {

    /** 列表查询的关联字段，避免 N+1 查询 */
    String JOIN_FIELDS = "a.*, u.nickname AS user_nickname, ar.title AS article_title " +
            "FROM appeal a LEFT JOIN user u ON a.user_id = u.id " +
            "LEFT JOIN article ar ON a.article_id = ar.id ";

    /** 新增申诉，初始状态为待处理 */
    @Insert("INSERT INTO appeal (article_id, user_id, reason, status) " +
            "VALUES (#{articleId}, #{userId}, #{reason}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Appeal appeal);

    @Select("SELECT * FROM appeal WHERE id = #{id}")
    Appeal findById(Integer id);

    /** 管理员分页查询全部申诉 */
    @Select("SELECT " + JOIN_FIELDS + "ORDER BY a.create_time DESC LIMIT #{offset}, #{size}")
    List<Appeal> findAll(@Param("offset") int offset, @Param("size") int size);

    /** 作者查看自己的申诉记录 */
    @Select("SELECT " + JOIN_FIELDS + "WHERE a.user_id = #{userId} ORDER BY a.create_time DESC")
    List<Appeal> findByUserId(Integer userId);

    /** 查询某篇文章是否存在待处理申诉，防止重复提交 */
    @Select("SELECT COUNT(*) FROM appeal WHERE article_id = #{articleId} " +
            "AND user_id = #{userId} AND status = 0")
    long countPending(@Param("articleId") Integer articleId, @Param("userId") Integer userId);

    @Select("SELECT COUNT(*) FROM appeal")
    long countAll();

    /** 待处理申诉数，供管理端概览统计 */
    @Select("SELECT COUNT(*) FROM appeal WHERE status = 0")
    long countPendingAll();

    /** 是否存在已批准的申诉，用于限制"恢复公开"只能由管理员在申诉通过后执行 */
    @Select("SELECT COUNT(*) FROM appeal WHERE article_id = #{articleId} AND status = 1")
    long countApproved(@Param("articleId") Integer articleId);

    /** 处理申诉：更新状态、结果、处理人与处理时间 */
    @Update("UPDATE appeal SET status = #{status}, handle_result = #{handleResult}, " +
            "handler_id = #{handlerId}, handle_time = NOW() WHERE id = #{id}")
    int handle(@Param("id") Integer id,
               @Param("status") Integer status,
               @Param("handleResult") String handleResult,
               @Param("handlerId") Integer handlerId);
}
