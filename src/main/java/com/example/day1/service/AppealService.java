package com.example.day1.service;

import com.example.day1.common.PageResult;
import com.example.day1.entity.Appeal;
import com.example.day1.entity.Article;
import com.example.day1.mapper.AppealMapper;
import com.example.day1.mapper.ArticleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 文章下架申诉业务：作者提交申诉、查看自己的申诉；管理员分页审核与复核。
 *
 * <p>关键约束：只有被管理员下架（taken_down=1）文章的作者本人才能申诉；
 * 同一篇文章同时只允许存在一条待处理申诉，避免重复占用管理员时间。</p>
 */
@Service
public class AppealService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppealService.class);

    @Autowired
    private AppealMapper appealMapper;

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 作者提交申诉。
     *
     * @return true 提交成功；false 参数非法、文章未下架、非作者本人或已有待处理申诉
     */
    public boolean submit(Integer userId, Integer articleId, String reason) {
        if (userId == null || articleId == null || reason == null) {
            return false;
        }
        String trimmedReason = reason.trim();
        if (trimmedReason.isEmpty() || trimmedReason.length() > Appeal.MAX_REASON_LENGTH) {
            return false;
        }

        Article article = articleMapper.findById(articleId);
        if (article == null || !userId.equals(article.getUserId())) {
            return false;
        }
        // 仅被管理员下架的文章可申诉；作者主动设为私密不属于处罚，无需申诉
        if (article.getTakenDown() == null || article.getTakenDown() != 1) {
            return false;
        }
        if (appealMapper.countPending(articleId, userId) > 0) {
            return false;
        }

        Appeal appeal = new Appeal();
        appeal.setArticleId(articleId);
        appeal.setUserId(userId);
        appeal.setReason(trimmedReason);
        appeal.setStatus(Appeal.STATUS_PENDING);
        appealMapper.insert(appeal);
        LOGGER.info("用户 {} 对文章 {} 提交申诉，申诉ID={}", userId, articleId, appeal.getId());
        return true;
    }

    /** 按 ID 查询申诉（供管理端复核与通知使用） */
    public Appeal findById(Integer id) {
        return appealMapper.findById(id);
    }

    /** 作者查看自己的申诉记录 */
    public List<Appeal> findByUserId(Integer userId) {
        return appealMapper.findByUserId(userId);
    }

    /** 管理员分页查询全部申诉 */
    public PageResult<Appeal> findAll(int offset, int size) {
        List<Appeal> list = appealMapper.findAll(offset, size);
        return new PageResult<>(list, appealMapper.countAll(),
                offset / Math.max(size, 1) + 1, size);
    }

    /**
     * 管理员复核申诉。批准仅代表复核通过，文章仍保持下架；
     * 恢复公开必须由管理员在内容审核列表单独操作，用户无权自行恢复。
     *
     * @return true 处理成功；false 状态非法、申诉不存在/已处理或文章已不存在
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean handle(Integer appealId, Integer status, String handleResult, Integer handlerId) {
        if (status == null || (status != Appeal.STATUS_APPROVED && status != Appeal.STATUS_REJECTED)) {
            return false;
        }
        Appeal appeal = appealMapper.findById(appealId);
        if (appeal == null || !Integer.valueOf(Appeal.STATUS_PENDING).equals(appeal.getStatus())) {
            return false;
        }
        // 批准前确认文章仍在，避免出现"通过申诉但无法恢复"的悬空状态
        if (articleMapper.findById(appeal.getArticleId()) == null) {
            return false;
        }
        String result = handleResult == null ? "" : handleResult.trim();
        return appealMapper.handle(appealId, status, result, handlerId) > 0;
    }

    /** 待处理申诉数，供管理端概览统计 */
    public long countPending() {
        return appealMapper.countPendingAll();
    }

    /** 文章是否已有通过复核的申诉（恢复公开的前置条件） */
    public boolean hasApproved(Integer articleId) {
        return articleId != null && appealMapper.countApproved(articleId) > 0;
    }
}
