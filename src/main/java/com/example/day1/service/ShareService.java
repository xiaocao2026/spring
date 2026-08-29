package com.example.day1.service;
import com.example.day1.entity.Message;
import com.example.day1.mapper.FollowMapper;
import com.example.day1.mapper.MessageMapper;
import com.example.day1.mapper.ShareMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 分享业务逻辑层
 * 支持多用户分享，并将分享结果写入聊天记录
 */
@Service
public class ShareService {

    @Autowired
    private ShareMapper shareMapper;

    @Autowired
    private ArticleService articleService;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private FollowMapper followMapper;

    /**
     * 分享文章给多个好友
     */
    public ShareResult share(Integer articleId, Integer userId, List<Integer> targetUserIds) {
        List<Integer> successList = new ArrayList<>();
        List<String> failList = new ArrayList<>();

        for (Integer targetId : targetUserIds) {
            String result = shareToSingle(articleId, userId, targetId);
            if ("success".equals(result)) {
                successList.add(targetId);
                saveShareMessage(userId, targetId, articleId, "分享成功");
            } else {
                failList.add("用户" + targetId + "：" + result);
                saveShareMessage(userId, targetId, articleId, "分享失败：" + result);
            }
        }
        return new ShareResult(successList, failList);
    }

    /**
     * 分享给单个用户
     * 遵守私信规则：
     * 1. 互关 → 不限制
     * 2. 对方已回复 → 不限制
     * 3. 否则最多3条
     */
    private String shareToSingle(Integer articleId, Integer userId, Integer targetId) {
        // 检查是否互相关注
        boolean mutualFollowing = followMapper.isFollowing(userId, targetId)
                && followMapper.isFollowing(targetId, userId);

        if (!mutualFollowing) {
            int unrepliedCount = messageMapper.countUnrepliedMessages(userId, targetId);
            if (unrepliedCount >= 3) {
                return "对方未回复且未互关，最多发送3条消息";
            }
        }

        shareMapper.insert(articleId, userId, targetId);
        articleService.incrementShareCount(articleId);
        return "success";
    }

    /**
     * 保存分享消息到聊天记录
     */
    private void saveShareMessage(Integer senderId, Integer receiverId, Integer articleId, String result) {
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent("[SHARE]" + articleId + "|" + result);
        messageMapper.insert(message);
    }

    public static class ShareResult {
        private final List<Integer> successList;
        private final List<String> failList;
        public ShareResult(List<Integer> successList, List<String> failList) {
            this.successList = successList;
            this.failList = failList;
        }
        public List<Integer> getSuccessList() { return successList; }
        public List<String> getFailList() { return failList; }
    }

}
