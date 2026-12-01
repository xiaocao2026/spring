package com.example.day1.controller;

import com.example.day1.common.PageResult;
import com.example.day1.common.RequireRole;
import com.example.day1.common.Result;
import com.example.day1.common.Roles;
import com.example.day1.common.SystemNotice;
import com.example.day1.common.UserStatus;
import com.example.day1.entity.AdminAudit;
import com.example.day1.entity.Appeal;
import com.example.day1.entity.Article;
import com.example.day1.entity.Comment;
import com.example.day1.entity.Notice;
import com.example.day1.entity.Report;
import com.example.day1.entity.User;
import com.example.day1.mapper.ArticleMapper;
import com.example.day1.mapper.CommentMapper;
import com.example.day1.mapper.UserMapper;
import com.example.day1.service.AdminAuditService;
import com.example.day1.service.AppealService;
import com.example.day1.service.ArticleLogService;
import com.example.day1.service.ArticleService;
import com.example.day1.service.MessageService;
import com.example.day1.service.NoticeService;
import com.example.day1.service.ReportService;
import com.example.day1.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员接口（仅 role=3 可访问）。
 *
 * <p>覆盖四类治理能力：
 * <ol>
 *   <li>用户管理：分页、改角色、禁用/启用；</li>
 *   <li>内容审核：文章列表、下架文章、评论列表、删除评论；</li>
 *   <li>统计与日志：运营概览、文章审计日志、管理操作审计；</li>
 *   <li>举报处理：分页查看、维持原状/下架处理。</li>
 * </ol>
 * </p>
 *
 * <p>安全约束：
 * <ul>
 *   <li>路径 /api/admin/** 不在 JwtInterceptor 放行清单，未登录返回 401；</li>
 *   <li>每个方法标注 {@link RequireRole}，由 RoleAspect 实时查库校验管理员角色；</li>
 *   <li>禁止修改或禁用自己，防止管理员自锁；</li>
 *   <li>绝不返回用户密码字段；所有写操作写入 admin_audit。</li>
 * </ul>
 * </p>
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "管理员接口", description = "仅 role=3 管理员可访问；需携带 JWT（Authorization: Bearer <token>）。"
        + "角色实时查库校验，普通用户访问返回 403，未登录返回 401。所有写操作写入 admin_audit 审计表。")
@SecurityRequirement(name = "UserToken")
public class AdminController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminController.class);

    /** 分页大小上限，防止一次性拉全表 */
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int AUDIT_LIMIT = 50;

    @Autowired
    private UserService userService;
    @Autowired
    private ArticleService articleService;
    @Autowired
    private ReportService reportService;
    @Autowired
    private AppealService appealService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private NoticeService noticeService;
    @Autowired
    private AdminAuditService adminAuditService;
    @Autowired
    private ArticleLogService articleLogService;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private UserMapper userMapper;

    /** 从 request 属性取当前登录管理员 ID（JwtInterceptor 已注入） */
    private Integer currentAdminId(HttpServletRequest request) {
        Object attr = request.getAttribute("userId");
        return attr instanceof Integer ? (Integer) attr : null;
    }

    /** 分页参数规范化 */
    private int[] normalizePage(int page, int size) {
        return new int[]{Math.max(page, 1), Math.min(Math.max(size, 1), MAX_PAGE_SIZE)};
    }

    // ==================== 1. 用户管理 ====================

    @Operation(summary = "分页查询用户列表", description = "鉴权：仅管理员。密码字段已脱敏。")
    @RequireRole
    @GetMapping("/users")
    public Result<PageResult<User>> listUsers(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        int[] p = normalizePage(page, size);
        List<User> users = userService.findAllUsers((p[0] - 1) * p[1], p[1]);
        for (User user : users) {
            user.setPassword(null);
        }
        return Result.success(new PageResult<>(users, userService.countUsers(), p[0], p[1]));
    }

    /**
     * PUT /api/admin/users/{id}/role  body: {"role": 1 或 3}
     * 禁止改自己的角色，防止系统无管理员可用。
     */
    @Operation(summary = "修改用户角色", description = "鉴权：仅管理员。仅支持 role=1/3，禁止修改自己的角色，改后即时生效。")
    @RequireRole
    @PutMapping("/users/{id}/role")
    public Result<String> changeRole(@PathVariable Integer id,
                                     @RequestBody Map<String, Object> body,
                                     HttpServletRequest request) {
        Integer adminId = currentAdminId(request);
        if (adminId != null && adminId.equals(id)) {
            return Result.error(400, "不能修改自己的角色");
        }
        Object roleValue = body.get("role");
        if (roleValue == null) {
            return Result.error(400, "role 参数不能为空");
        }
        Integer role;
        try {
            role = Integer.valueOf(roleValue.toString());
        } catch (NumberFormatException e) {
            return Result.error(400, "role 参数必须是数字");
        }
        if (role != Roles.USER && role != Roles.ADMIN) {
            return Result.error(400, "role 只支持 1(普通用户) 或 3(管理员)");
        }
        if (!userService.updateRole(id, role)) {
            return Result.error(404, "用户不存在");
        }
        adminAuditService.record(adminId, "CHANGE_ROLE", "USER", id,
                "角色改为 " + role + "，立即生效");
        LOGGER.info("管理员 {} 将用户 {} 角色改为 {}", adminId, id, role);
        return Result.success("角色修改成功，已立即生效");
    }

    /**
     * PUT /api/admin/users/{id}/status  body: {"status": 1 或 0}
     * 禁止禁用自己；禁用后该用户已签发的 token 立即失效。
     */
    @Operation(summary = "禁用/启用用户", description = "鉴权：仅管理员。禁止禁用自己；禁用后该用户未过期 JWT 立即失效。")
    @RequireRole
    @PutMapping("/users/{id}/status")
    public Result<String> toggleUserStatus(@PathVariable Integer id,
                                           @RequestBody Map<String, Object> body,
                                           HttpServletRequest request) {
        Integer adminId = currentAdminId(request);
        if (adminId != null && adminId.equals(id)) {
            return Result.error(400, "不能禁用自己");
        }
        Object statusValue = body.get("status");
        if (statusValue == null) {
            return Result.error(400, "status 参数不能为空");
        }
        Integer status;
        try {
            status = Integer.valueOf(statusValue.toString());
        } catch (NumberFormatException e) {
            return Result.error(400, "status 参数必须是数字");
        }
        if (status != UserStatus.NORMAL && status != UserStatus.DISABLED) {
            return Result.error(400, "status 只支持 1(正常) 或 0(禁用)");
        }
        if (!userService.updateStatus(id, status)) {
            return Result.error(404, "用户不存在");
        }
        adminAuditService.record(adminId,
                status == UserStatus.DISABLED ? "DISABLE_USER" : "ENABLE_USER",
                "USER", id, "账号状态改为 " + status);
        LOGGER.info("管理员 {} 将用户 {} 状态改为 {}", adminId, id, status);
        return Result.success(status == UserStatus.DISABLED ? "账号已禁用" : "账号已启用");
    }

    // ==================== 2. 内容审核 ====================

    @Operation(summary = "分页查询全部文章（含私密）", description = "鉴权：仅管理员。")
    @RequireRole
    @GetMapping("/articles")
    public Result<PageResult<Article>> listAllArticles(@RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        int[] p = normalizePage(page, size);
        return Result.success(new PageResult<>(
                articleService.findAllForAdmin((p[0] - 1) * p[1], p[1]),
                articleMapper.countAllArticles(), p[0], p[1]));
    }

    @Operation(summary = "下架违规文章", description = "鉴权：仅管理员。文章转为私密（不物理删除），站内通知作者可申诉，写 admin_audit 与 article_log 双审计。")
    @RequireRole
    @DeleteMapping("/articles/{id}")
    public Result<String> takeDownArticle(@PathVariable Integer id, HttpServletRequest request) {
        Article article = articleService.takeDownByAdmin(id);
        if (article == null) {
            return Result.error(404, "文章不存在");
        }
        Integer adminId = currentAdminId(request);
        adminAuditService.record(adminId, "TAKE_DOWN_ARTICLE", "ARTICLE", id, "违规文章已转私密并通知作者");
        articleLogService.save(id, "ADMIN_TAKE_DOWN", "已转私密", String.valueOf(adminId));
        // takeDownByAdmin 返回更新前的对象，taken_down!=1 表示首次下架，避免重复通知
        if (!Integer.valueOf(1).equals(article.getTakenDown())) {
            messageService.sendSystemNotice(adminId, article.getUserId(),
                    SystemNotice.articleTakenDown(article.getTitle()));
        }
        LOGGER.info("管理员 {} 下架文章 {}，已通知作者 {}", adminId, id, article.getUserId());
        return Result.success("文章已下架并转为私密，已通知作者可申诉");
    }

    /**
     * 恢复公开只能由管理员执行，且有已批准的申诉作为前置条件。
     * 用户自己的 PUT /articles/{id}、PUT /articles/{id}/status 对下架文章均被拒绝。
     */
    @Operation(summary = "恢复公开已下架文章", description = "鉴权：仅管理员。仅当该文章存在已批准申诉时可用；"
            + "写 admin_audit 与 article_log，并站内通知作者。")
    @RequireRole
    @PutMapping("/articles/{id}/restore")
    public Result<String> restoreArticle(@PathVariable Integer id, HttpServletRequest request) {
        Article article = articleMapper.findById(id);
        if (article == null) {
            return Result.error(404, "文章不存在");
        }
        if (!Integer.valueOf(1).equals(article.getTakenDown())) {
            return Result.error(400, "文章未被管理员下架，无需恢复");
        }
        if (!appealService.hasApproved(id)) {
            return Result.error(400, "该文章暂无已通过的申诉，不能恢复公开");
        }
        Integer adminId = currentAdminId(request);
        if (!articleService.restoreByAdmin(id)) {
            return Result.error(500, "恢复公开失败");
        }
        adminAuditService.record(adminId, "RESTORE_ARTICLE", "ARTICLE", id,
                "申诉通过后由管理员恢复公开");
        articleLogService.save(id, "ADMIN_RESTORE", "申诉通过恢复公开", String.valueOf(adminId));
        messageService.sendSystemNotice(adminId, article.getUserId(),
                SystemNotice.articleRestored(article.getTitle()));
        LOGGER.info("管理员 {} 恢复文章 {} 为公开，作者 {}", adminId, id, article.getUserId());
        return Result.success("文章已恢复公开，已通知作者");
    }

    @Operation(summary = "分页查询全部评论", description = "鉴权：仅管理员。")
    @RequireRole
    @GetMapping("/comments")
    public Result<PageResult<Comment>> listAllComments(@RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        int[] p = normalizePage(page, size);
        return Result.success(new PageResult<>(
                commentMapper.findAllForAdmin((p[0] - 1) * p[1], p[1]),
                commentMapper.countAllComments(), p[0], p[1]));
    }

    @Operation(summary = "删除违规评论（含子回复）", description = "鉴权：仅管理员。同步递减文章评论计数，写 admin_audit。")
    @RequireRole
    @DeleteMapping("/comments/{id}")
    public Result<String> deleteComment(@PathVariable Integer id, HttpServletRequest request) {
        Comment comment = commentMapper.findById(id);
        if (comment == null) {
            return Result.error(404, "评论不存在");
        }
        commentMapper.deleteWithReplies(id);
        articleService.decrementCommentCount(comment.getArticleId());
        Integer adminId = currentAdminId(request);
        adminAuditService.record(adminId, "DELETE_COMMENT", "COMMENT", id,
                "违规评论删除，所属文章 " + comment.getArticleId());
        LOGGER.info("管理员 {} 删除评论 {}", adminId, id);
        return Result.success("评论已删除");
    }

    // ==================== 3. 统计与日志 ====================

    @Operation(summary = "运营概览统计", description = "鉴权：仅管理员。用户数/文章数/评论数/待处理举报数。")
    @RequireRole
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", userMapper.countAllUsers());
        data.put("totalArticles", articleMapper.countAllArticles());
        data.put("publicArticles", articleMapper.countPublicArticles());
        data.put("todayArticles", articleMapper.countTodayArticles());
        data.put("totalComments", commentMapper.countAllComments());
        data.put("pendingReports", reportService.countPending());
        data.put("pendingAppeals", appealService.countPending());
        data.put("totalNotices", noticeService.countAll());
        return Result.success(data);
    }

    @Operation(summary = "管理操作审计日志", description = "鉴权：仅管理员。返回最近 50 条 admin_audit 记录。")
    @RequireRole
    @GetMapping("/audit-logs")
    public Result<List<AdminAudit>> auditLogs() {
        return Result.success(adminAuditService.findRecent(AUDIT_LIMIT));
    }

    @Operation(summary = "文章事件审计日志", description = "鉴权：仅管理员。来自 Kafka 消费落库的 article_log。")
    @RequireRole
    @GetMapping("/article-logs")
    public Result<?> articleLogs() {
        return Result.success(articleLogService.selectRecent());
    }

    @Operation(summary = "读取应用系统日志", description = "鉴权：仅管理员。lines 范围 1~200，读取 logs/blog.log 末尾 N 行。")
    @RequireRole
    @GetMapping("/system-logs")
    public Result<List<String>> systemLogs(@RequestParam(defaultValue = "30") int lines) {
        int safeLines = Math.min(Math.max(lines, 1), 200);
        Path logPath = Paths.get("logs", "blog.log");
        try (BufferedReader reader = Files.newBufferedReader(logPath, StandardCharsets.UTF_8)) {
            List<String> allLines = reader.lines().toList();
            int start = Math.max(0, allLines.size() - safeLines);
            return Result.success(allLines.subList(start, allLines.size()));
        } catch (Exception e) {
            LOGGER.warn("读取应用日志失败：{}", e.getMessage());
            return Result.error(500, "日志读取失败");
        }
    }

    // ==================== 4. 举报处理 ====================

    /** POST /api/reports 用户提交举报（需登录，由 ReportController 提供） */

    @Operation(summary = "分页查询举报列表", description = "鉴权：仅管理员。")
    @RequireRole
    @GetMapping("/reports")
    public Result<PageResult<Report>> listReports(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        int[] p = normalizePage(page, size);
        return Result.success(reportService.findAll((p[0] - 1) * p[1], p[1]));
    }

    /**
     * PUT /api/admin/reports/{id}/handle
     * body: {"status": 1或2, "handleResult": "说明"}
     * status: 1=维持原状，2=下架内容
     */
    @Operation(summary = "处理举报", description = "鉴权：仅管理员。status=1 维持原状 / 2 文章转私密（可申诉）、评论级联删除；"
            + "处理结果站内通知举报人和被举报内容作者，写 admin_audit 与 article_log。")
    @RequireRole
    @PutMapping("/reports/{id}/handle")
    public Result<String> handleReport(@PathVariable Integer id,
                                       @RequestBody Map<String, Object> body,
                                       HttpServletRequest request) {
        Object statusValue = body.get("status");
        Object resultValue = body.get("handleResult");
        if (statusValue == null) {
            return Result.error(400, "status 参数不能为空");
        }
        Integer status;
        try {
            status = Integer.valueOf(statusValue.toString());
        } catch (NumberFormatException e) {
            return Result.error(400, "status 参数必须是数字");
        }
        String handleResult = resultValue == null ? "" : resultValue.toString();
        Integer adminId = currentAdminId(request);
        if (!reportService.handle(id, status, handleResult, adminId)) {
            return Result.error(400, "举报不存在或状态非法");
        }
        String action = status == 2 ? "违规内容下架（文章转私密/评论删除）" : "维持原状";
        adminAuditService.record(adminId, "HANDLE_REPORT", "REPORT", id,
                action + "，举报#" + id + "，已通知举报人与作者，" + handleResult);
        LOGGER.info("管理员 {} 处理举报 {}，结果 {}", adminId, id, status);
        return Result.success("举报已处理，" + action + "，结果已通知举报人和作者");
    }

    // ==================== 5. 申诉处理 ====================

    @Operation(summary = "分页查询申诉列表", description = "鉴权：仅管理员。含申诉人昵称与文章标题。")
    @RequireRole
    @GetMapping("/appeals")
    public Result<PageResult<Appeal>> listAppeals(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        int[] p = normalizePage(page, size);
        return Result.success(appealService.findAll((p[0] - 1) * p[1], p[1]));
    }

    /**
     * PUT /api/admin/appeals/{id}/handle
     * body: {"status": 1或2, "handleResult": "说明"}
     * status: 1=批准（等待管理员恢复公开） 2=驳回（维持下架）
     */
    @Operation(summary = "复核申诉", description = "鉴权：仅管理员。status=1 批准申诉（文章仍下架，需管理员另行恢复公开）"
            + " / 2 驳回维持下架；站内通知作者，写 admin_audit 审计。")
    @RequireRole
    @PutMapping("/appeals/{id}/handle")
    public Result<String> handleAppeal(@PathVariable Integer id,
                                       @RequestBody Map<String, Object> body,
                                       HttpServletRequest request) {
        Object statusValue = body.get("status");
        if (statusValue == null) {
            return Result.error(400, "status 参数不能为空");
        }
        Integer status;
        try {
            status = Integer.valueOf(statusValue.toString());
        } catch (NumberFormatException e) {
            return Result.error(400, "status 参数必须是数字");
        }
        Object resultValue = body.get("handleResult");
        String handleResult = resultValue == null ? "" : resultValue.toString();
        Integer adminId = currentAdminId(request);

        Appeal appeal = appealService.findById(id);
        if (appeal == null) {
            return Result.error(404, "申诉不存在");
        }
        if (!appealService.handle(id, status, handleResult, adminId)) {
            return Result.error(400, "申诉已处理或状态非法");
        }

        Article article = articleMapper.findById(appeal.getArticleId());
        String title = article == null ? "文章#" + appeal.getArticleId() : article.getTitle();
        String notice = status == Appeal.STATUS_APPROVED
                ? SystemNotice.appealApproved(title)
                : SystemNotice.appealRejected(title, handleResult);
        messageService.sendSystemNotice(adminId, appeal.getUserId(), notice);

        adminAuditService.record(adminId, "HANDLE_APPEAL", "APPEAL", id,
                (status == Appeal.STATUS_APPROVED ? "批准申诉，文章仍下架待管理员恢复公开" : "驳回申诉，维持下架")
                        + "，申诉#" + id + "，" + handleResult);
        LOGGER.info("管理员 {} 复核申诉 {}，结果 {}", adminId, id, status);
        return Result.success(status == Appeal.STATUS_APPROVED
                ? "申诉已批准，请在内容审核中恢复文章公开" : "申诉已驳回，维持原处理");
    }

    // ==================== 6. 公告管理 ====================

    /** body: {"title": "公告标题", "content": "公告正文"} */
    @Operation(summary = "发布平台公告", description = "鉴权：仅管理员。公告对所有登录用户可见，"
            + "发布同时向所有正常状态用户广播站内通知（管理员本人除外），写 admin_audit。")
    @RequireRole
    @PostMapping("/notices")
    public Result<String> publishNotice(@RequestBody Map<String, Object> body,
                                        HttpServletRequest request) {
        Object titleValue = body.get("title");
        Object contentValue = body.get("content");
        if (titleValue == null || contentValue == null) {
            return Result.error(400, "标题和正文不能为空");
        }
        Integer adminId = currentAdminId(request);
        Integer noticeId = noticeService.publish(adminId,
                titleValue.toString(), contentValue.toString());
        if (noticeId == null) {
            return Result.error(400, "标题不超过200字、正文不超过2000字，且不能为空");
        }
        adminAuditService.record(adminId, "PUBLISH_NOTICE", "NOTICE", noticeId,
                "公告标题=" + titleValue.toString().trim() + "，已广播站内通知");
        LOGGER.info("管理员 {} 发布公告 {}", adminId, noticeId);
        return Result.success("公告已发布，所有用户均可查看并收到站内通知");
    }

    @Operation(summary = "删除平台公告", description = "鉴权：仅管理员。删除后用户公告列表不再展示，写 admin_audit。")
    @RequireRole
    @DeleteMapping("/notices/{id}")
    public Result<String> deleteNotice(@PathVariable Integer id, HttpServletRequest request) {
        Notice notice = noticeService.findById(id);
        if (notice == null) {
            return Result.error(404, "公告不存在");
        }
        Integer adminId = currentAdminId(request);
        if (!noticeService.delete(id)) {
            return Result.error(404, "公告不存在");
        }
        adminAuditService.record(adminId, "DELETE_NOTICE", "NOTICE", id, "公告《" + notice.getTitle() + "》已删除");
        LOGGER.info("管理员 {} 删除公告 {}", adminId, id);
        return Result.success("公告已删除");
    }
}
