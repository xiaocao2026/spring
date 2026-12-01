package com.example.day1.mapper;

import com.example.day1.entity.AdminAudit;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 管理员操作审计数据访问层。
 */
@Mapper
public interface AdminAuditMapper {

    @Insert("INSERT INTO admin_audit (admin_id, action, target_type, target_id, detail) " +
            "VALUES (#{adminId}, #{action}, #{targetType}, #{targetId}, #{detail})")
    void insert(AdminAudit audit);

    @Select("SELECT * FROM admin_audit ORDER BY create_time DESC LIMIT #{limit}")
    List<AdminAudit> findRecent(@Param("limit") int limit);
}
