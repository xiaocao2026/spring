package com.example.day1.service;

import com.example.day1.entity.Message;
import com.example.day1.mapper.FollowMapper;
import com.example.day1.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * 私信业务逻辑层
 * 实现未互关时最多发3条的规则
 */
@Service
public class MessageService {
    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private FollowMapper followMapper;

    /**
     * 发送私信
     */
    public String send(Integer senderId, Integer receiverId, String content) {
        boolean mutualFollowing = followMapper.isFollowing(senderId, receiverId)
                && followMapper.isFollowing(receiverId, senderId);

        if (!mutualFollowing) {
            int unrepliedCount = messageMapper.countUnrepliedMessages(senderId, receiverId);
            if (unrepliedCount >= 3) {
                return "对方未回复且未互关，最多发送3条消息";
            }
        }

        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        messageMapper.insert(message);
        return "发送成功";
    }

    /**
     * 发送系统通知（管理员处置结果），绕过"未互关最多3条"的防骚扰规则。
     * 系统通知代表平台行为，不属于用户私信，因此不受互动限制约束。
     *
     * @param adminId    发送方管理员 ID
     * @param receiverId 接收方用户 ID
     * @param content    通知内容
     */
    public void sendSystemNotice(Integer adminId, Integer receiverId, String content) {
        Message message = new Message();
        message.setSenderId(adminId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        messageMapper.insert(message);
    }

    /**
     * 标记对方发的消息为已回复
     */
    public void markReplied(Integer currentUserId, Integer otherUserId) {
        messageMapper.markReplied(otherUserId, currentUserId);
    }

    /**
     * 标记与某人的所有消息为已读
     */
    public void markAllRead(Integer userId, Integer otherUserId) {
        messageMapper.markAllRead(userId, otherUserId);
    }

    /**
     * 获取完整对话记录
     */
    public List<Message> findConversation(Integer userIdA, Integer userIdB) {
        return messageMapper.findConversation(userIdA, userIdB);
    }

    public List<Message> findReceived(Integer userId) {
        return messageMapper.findReceived(userId);
    }

    public List<Message> findSent(Integer userId) {
        return messageMapper.findSent(userId);
    }

    public void markRead(Integer id, Integer userId) {
        messageMapper.markRead(id, userId);
    }
}
