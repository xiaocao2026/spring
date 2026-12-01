package com.example.day1.service;

import com.example.day1.entity.AdminAudit;
import com.example.day1.mapper.AdminAuditMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员操作审计服务。
 *
 * <p>所有治理动作必须调用 record() 留痕，便于事后追溯。</p>
 */
@Service
public class AdminAuditService {

    @Autowired
    private AdminAuditMapper adminAuditMapper;

    /** 记录一条管理操作 */
    public void record(Integer adminId, String action, String targetType,
                       Integer targetId, String detail) {
        AdminAudit audit = new AdminAudit();
        audit.setAdminId(adminId);
        audit.setAction(action);
        audit.setTargetType(targetType);
        audit.setTargetId(targetId);
        audit.setDetail(detail);
        adminAuditMapper.insert(audit);
    }

    /** 查询最近 N 条审计记录 */
    public List<AdminAudit> findRecent(int limit) {
        return adminAuditMapper.findRecent(limit);
    }
}
