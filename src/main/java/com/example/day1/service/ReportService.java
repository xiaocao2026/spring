package com.example.day1.service;

import com.example.day1.common.PageResult;
import com.example.day1.common.SystemNotice;
import com.example.day1.entity.Article;
import com.example.day1.entity.Comment;
import com.example.day1.entity.Report;
import com.example.day1.mapper.ArticleMapper;
import com.example.day1.mapper.CommentMapper;
import com.example.day1.mapper.ReportMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 举报业务：用户提交举报，管理员分页查看与处理。
 */
@Service
public class ReportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReportService.class);

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private ArticleService articleService;

    @Autowired
    private ArticleLogService articleLogService;

    @Autowired
    private MessageService messageService;

    /**
     * 提交举报。
     *
     * @return 处理结果：true 成功；false 参数非法、目标不存在或重复举报
     */
    public boolean submit(Report report) {
        if (report.getReporterId() == null || report.getTargetId() == null
                || report.getTargetType() == null || report.getReason() == null
                || report.getReason().trim().isEmpty()) {
            return false;
        }
        // 防重复举报
        if (reportMapper.countDuplicate(report.getReporterId(),
                report.getTargetType(), report.getTargetId()) > 0) {
            return false;
        }
        // 校验目标存在并推断被举报作者，避免前端伪造 targetUserId
        Integer targetUserId = resolveTargetUserId(report.getTargetType(), report.getTargetId());
        if (targetUserId == null) {
            return false;
        }
        report.setTargetUserId(targetUserId);
        report.setStatus(Report.STATUS_PENDING);
        reportMapper.insert(report);
        LOGGER.info("用户 {} 举报 {} {}", report.getReporterId(),
                report.getTargetType(), report.getTargetId());
        return true;
    }

    /** 根据目标类型查询作者 ID，防止前端伪造 */
    private Integer resolveTargetUserId(String targetType, Integer targetId) {
        if (Report.TARGET_ARTICLE.equals(targetType)) {
            Article article = articleMapper.findById(targetId);
            return article == null ? null : article.getUserId();
        }
        if (Report.TARGET_COMMENT.equals(targetType)) {
            Comment comment = commentMapper.findById(targetId);
            return comment == null ? null : comment.getUserId();
        }
        return null;
    }

    /** 管理员分页查看全部举报 */
    public PageResult<Report> findAll(int offset, int size) {
        List<Report> list = reportMapper.findAll(offset, size);
        return new PageResult<>(list, reportMapper.countAll(),
                offset / Math.max(size, 1) + 1, size);
    }

    /**
     * 处理举报。status=2 时被举报文章转为私密（不物理删除），并站内通知作者可申诉；
     * 评论仍按原逻辑级联删除。处置与举报状态更新放在同一事务中，避免"标记已下架但内容仍在"。
     *
     * @return true 处理成功；false 举报不存在、状态非法或目标类型不支持
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean handle(Integer reportId, Integer status, String handleResult, Integer handlerId) {
        if (status == null || (status != Report.STATUS_RESOLVED
                && status != Report.STATUS_TAKEN_DOWN)) {
            return false;
        }
        Report report = reportMapper.findById(reportId);
        if (report == null || !Integer.valueOf(Report.STATUS_PENDING).equals(report.getStatus())) {
            return false;
        }
        // 评论删除后无法再反查内容，必须在处置前生成通知文案中的目标描述
        String targetLabel = resolveTargetLabel(report);
        if (status == Report.STATUS_TAKEN_DOWN && !takeDownTarget(report, handlerId)) {
            return false;
        }
        if (reportMapper.handle(reportId, status, handleResult, handlerId) <= 0) {
            return false;
        }
        notifyResult(report, targetLabel, status, handleResult, handlerId);
        return true;
    }

    /** 生成通知里的目标描述，例如「文章《标题》」或「文章《标题》下的评论」 */
    private String resolveTargetLabel(Report report) {
        if (Report.TARGET_ARTICLE.equals(report.getTargetType())) {
            Article article = articleMapper.findById(report.getTargetId());
            return article == null ? "文章#" + report.getTargetId()
                    : "文章《" + article.getTitle() + "》";
        }
        if (Report.TARGET_COMMENT.equals(report.getTargetType())) {
            Comment comment = commentMapper.findById(report.getTargetId());
            if (comment == null) {
                return "评论#" + report.getTargetId();
            }
            Article article = articleMapper.findById(comment.getArticleId());
            return article == null ? "评论#" + report.getTargetId()
                    : "文章《" + article.getTitle() + "》下的评论";
        }
        return "举报内容#" + report.getTargetId();
    }

    /**
     * 举报处理结果双向通知：举报人收到处理结论，被举报内容作者收到处置说明。
     * 两者为同一人时只通知一次；作者 ID 为空（历史数据）时跳过，不影响主流程。
     */
    private void notifyResult(Report report, String targetLabel, Integer status,
                              String handleResult, Integer handlerId) {
        String outcome = status == Report.STATUS_TAKEN_DOWN ? "已下架" : "维持原状，内容保留";
        String suffix = handleResult == null || handleResult.trim().isEmpty()
                ? "" : "管理员说明：" + handleResult.trim() + "。";
        if (status == Report.STATUS_TAKEN_DOWN) {
            suffix += Report.TARGET_ARTICLE.equals(report.getTargetType())
                    ? "文章已转私密，作者可提交申诉。"
                    : "违规评论已删除。";
        }
        if (report.getReporterId() != null) {
            messageService.sendSystemNotice(handlerId, report.getReporterId(),
                    SystemNotice.reportToReporter(targetLabel, outcome, suffix));
        }
        Integer authorId = report.getTargetUserId();
        if (authorId != null && !authorId.equals(report.getReporterId())) {
            messageService.sendSystemNotice(handlerId, authorId,
                    SystemNotice.reportToAuthor(targetLabel, outcome, suffix));
        }
        LOGGER.info("举报 {} 处理结果已通知举报人 {} 与作者 {}", report.getId(),
                report.getReporterId(), authorId);
    }

    /**
     * 下架被举报内容：文章转为私密；评论级联删除并递减文章评论计数。
     * 结果通知统一由 {@link #notifyResult} 发出，避免同一举报产生重复站内信。
     * 目标已被处置时视为下架成功，避免同一目标的多条举报无法处理。
     *
     * @return true 目标已不存在或下架成功；false 目标类型不支持
     */
    private boolean takeDownTarget(Report report, Integer handlerId) {
        String targetType = report.getTargetType();
        Integer targetId = report.getTargetId();
        if (Report.TARGET_ARTICLE.equals(targetType)) {
            Article article = articleService.takeDownByAdmin(targetId);
            if (article != null) {
                articleLogService.save(targetId, "ADMIN_TAKE_DOWN_BY_REPORT",
                        "举报下架，已转私密", String.valueOf(handlerId));
            }
            return true;
        }
        if (Report.TARGET_COMMENT.equals(targetType)) {
            Comment comment = commentMapper.findById(targetId);
            if (comment != null) {
                commentMapper.deleteWithReplies(targetId);
                articleService.decrementCommentCount(comment.getArticleId());
            }
            return true;
        }
        LOGGER.warn("举报 {} 的目标类型非法：{}", report.getId(), targetType);
        return false;
    }

    /** 待处理举报数，供管理端概览统计 */
    public long countPending() {
        return reportMapper.countByStatus(Report.STATUS_PENDING);
    }
}
