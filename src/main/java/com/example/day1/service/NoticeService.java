package com.example.day1.service;

import com.example.day1.common.SystemNotice;
import com.example.day1.entity.Notice;
import com.example.day1.mapper.NoticeMapper;
import com.example.day1.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 平台公告业务：管理员发布/删除公告，发布后向所有正常状态用户广播站内通知。
 *
 * <p>公告对所有登录用户可见；站内通知是"接收"通道，管理员本人不重复接收自己发布的公告。</p>
 */
@Service
public class NoticeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NoticeService.class);

    /** 公告标题最大长度，与 notice.title 字段一致 */
    private static final int MAX_TITLE_LENGTH = 200;
    /** 公告正文最大长度，避免单条公告过长 */
    private static final int MAX_CONTENT_LENGTH = 2000;
    /** 站内通知正文上限，为 message.content varchar(1000) 留出文案空间 */
    private static final int NOTICE_TEXT_LIMIT = 600;

    @Autowired
    private NoticeMapper noticeMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MessageService messageService;

    /** 所有登录用户可见的最近公告 */
    public List<Notice> findRecent(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), Notice.MAX_PAGE_SIZE);
        return noticeMapper.findRecent(safeLimit);
    }

    public int countAll() {
        return noticeMapper.countAll();
    }

    /** 按 ID 查询公告，供管理端删除前校验 */
    public Notice findById(Integer id) {
        return id == null ? null : noticeMapper.findById(id);
    }

    /**
     * 发布公告并广播站内通知，公告入库与通知写入同事务。
     *
     * @return 公告 ID；参数非法返回 null
     */
    @Transactional(rollbackFor = Exception.class)
    public Integer publish(Integer adminId, String title, String content) {
        if (adminId == null || title == null || content == null) {
            return null;
        }
        String safeTitle = title.trim();
        String safeContent = content.trim();
        if (safeTitle.isEmpty() || safeTitle.length() > MAX_TITLE_LENGTH
                || safeContent.isEmpty() || safeContent.length() > MAX_CONTENT_LENGTH) {
            return null;
        }

        Notice notice = new Notice();
        notice.setTitle(safeTitle);
        notice.setContent(safeContent);
        notice.setAdminId(adminId);
        noticeMapper.insert(notice);

        String brief = safeContent.length() > NOTICE_TEXT_LIMIT
                ? safeContent.substring(0, NOTICE_TEXT_LIMIT) + "…" : safeContent;
        String noticeText = SystemNotice.announcement(safeTitle, brief);
        List<Integer> userIds = userMapper.findAllActiveUserIds();
        int sent = 0;
        for (Integer userId : userIds) {
            if (userId == null || userId.equals(adminId)) {
                continue;
            }
            messageService.sendSystemNotice(adminId, userId, noticeText);
            sent++;
        }
        LOGGER.info("管理员 {} 发布公告 {}，站内通知 {} 人", adminId, notice.getId(), sent);
        return notice.getId();
    }

    /** 删除公告，仅管理员可调用（权限由 Controller 切面保证） */
    public boolean delete(Integer id) {
        return id != null && noticeMapper.deleteById(id) > 0;
    }
}
