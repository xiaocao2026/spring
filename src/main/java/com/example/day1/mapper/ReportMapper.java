package com.example.day1.mapper;

import com.example.day1.entity.Report;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 举报数据访问层。
 */
@Mapper
public interface ReportMapper {

    /** 举报作者昵称子查询，避免 N+1 查询 */
    String REPORTER_NICKNAME = "(SELECT nickname FROM user WHERE id = r.reporter_id)";

    @Insert("INSERT INTO report (reporter_id, target_user_id, target_type, target_id, reason, status) " +
            "VALUES (#{reporterId}, #{targetUserId}, #{targetType}, #{targetId}, #{reason}, 0)")
    @org.apache.ibatis.annotations.Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Report report);

    /** 管理员分页查询（关联举报人昵称） */
    @Select("SELECT r.*, " + REPORTER_NICKNAME + " AS reporter_nickname " +
            "FROM report r WHERE r.status = #{status} " +
            "ORDER BY r.create_time DESC LIMIT #{offset}, #{size}")
    List<Report> findByStatus(@Param("status") int status,
                              @Param("offset") int offset,
                              @Param("size") int size);

    /** 管理员分页查询全部举报（不区分状态） */
    @Select("SELECT r.*, " + REPORTER_NICKNAME + " AS reporter_nickname " +
            "FROM report r ORDER BY r.create_time DESC LIMIT #{offset}, #{size}")
    List<Report> findAll(@Param("offset") int offset, @Param("size") int size);

    @Select("SELECT COUNT(*) FROM report WHERE status = #{status}")
    long countByStatus(@Param("status") int status);

    @Select("SELECT COUNT(*) FROM report")
    long countAll();

    @Select("SELECT * FROM report WHERE id = #{id}")
    Report findById(Integer id);

    /** 处理举报：更新状态、结果、处理人与处理时间 */
    @Update("UPDATE report SET status = #{status}, handle_result = #{handleResult}, " +
            "handler_id = #{handlerId}, handle_time = NOW() WHERE id = #{id}")
    int handle(@Param("id") Integer id,
               @Param("status") Integer status,
               @Param("handleResult") String handleResult,
               @Param("handlerId") Integer handlerId);

    /** 同一用户对同一目标重复举报时忽略（由唯一索引兜底，这里先查重） */
    @Select("SELECT COUNT(*) FROM report WHERE reporter_id = #{reporterId} " +
            "AND target_type = #{targetType} AND target_id = #{targetId}")
    long countDuplicate(@Param("reporterId") Integer reporterId,
                        @Param("targetType") String targetType,
                        @Param("targetId") Integer targetId);

    @Delete("DELETE FROM report WHERE id = #{id}")
    int deleteById(Integer id);
}
