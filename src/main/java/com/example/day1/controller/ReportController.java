package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.Report;
import com.example.day1.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 用户举报接口（需登录）。
 *
 * <p>路径 /reports/** 不在游客放行清单，未登录由 JwtInterceptor 返回 401。</p>
 */
@RestController
@Tag(name = "举报接口", description = "需登录（JWT）；游客访问返回 401。")
@SecurityRequirement(name = "UserToken")
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * POST /api/reports
     * body: {"targetType":"ARTICLE|COMMENT", "targetId":123, "reason":"垃圾广告"}
     */
    @Operation(summary = "提交举报", description = "鉴权：需登录（游客返回 401）。targetType=ARTICLE/COMMENT；"
            + "同一用户对同一目标只能举报一次；被举报用户由服务端推断，前端无法伪造。")
    @PostMapping("/api/reports")
    public Result<String> submit(@RequestBody Map<String, Object> body,
                                 HttpServletRequest request) {
        Object userIdAttr = request.getAttribute("userId");
        if (!(userIdAttr instanceof Integer)) {
            return Result.error(401, "请先登录");
        }

        Report report = new Report();
        report.setReporterId((Integer) userIdAttr);
        Object typeValue = body.get("targetType");
        Object idValue = body.get("targetId");
        Object reasonValue = body.get("reason");
        if (typeValue == null || idValue == null || reasonValue == null) {
            return Result.error(400, "参数不完整");
        }

        report.setTargetType(typeValue.toString().toUpperCase());
        try {
            report.setTargetId(Integer.valueOf(idValue.toString()));
        } catch (NumberFormatException e) {
            return Result.error(400, "targetId 必须是数字");
        }
        report.setReason(reasonValue.toString());

        boolean ok = reportService.submit(report);
        if (!ok) {
            return Result.error(400, "举报失败：目标不存在、理由为空或重复举报");
        }
        return Result.success("举报已提交，管理员会尽快处理");
    }
}
