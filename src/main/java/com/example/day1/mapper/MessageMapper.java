package com.example.day1.mapper;

import com.example.day1.entity.Message;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 私信数据访问层
 */
@Mapper
public interface MessageMapper {
    /**
     * 插入私信
     */
    @Insert("INSERT INTO message (sender_id, receiver_id, content, replied) VALUES (#{senderId}, #{receiverId}, #{content}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Message message);

    /**
     * 查收到的私信（按时间倒序）
     */
    @Select("SELECT * FROM message WHERE receiver_id = #{userId} ORDER BY create_time DESC")
    List<Message> findReceived(Integer userId);

    /**
     * 查发出的私信（按时间倒序）
     */
    @Select("SELECT * FROM message WHERE sender_id = #{userId} ORDER BY create_time DESC")
    List<Message> findSent(Integer userId);

    /**
     * 获取与某人的完整对话记录（关键方法）
     * 按时间正序排列：最旧的在最上面，最新的在最下面
     */
    @Select("SELECT * FROM message WHERE " +
            "(sender_id = #{userIdA} AND receiver_id = #{userIdB}) OR " +
            "(sender_id = #{userIdB} AND receiver_id = #{userIdA}) " +
            "ORDER BY create_time ASC")
    List<Message> findConversation(@Param("userIdA") Integer userIdA,
                                   @Param("userIdB") Integer userIdB);

    /**
     * 统计我发给某人且对方未回复的消息数
     * 用于私信限制规则
     */
    @Select("SELECT COUNT(*) FROM message WHERE sender_id = #{senderId} AND receiver_id = #{receiverId} AND replied = 0")
    int countUnrepliedMessages(@Param("senderId") Integer senderId, @Param("receiverId") Integer receiverId);

    /**
     * 标记对方发给我的消息为已回复
     */
    @Update("UPDATE message SET replied = 1 WHERE sender_id = #{senderId} AND receiver_id = #{receiverId} AND replied = 0")
    void markReplied(@Param("senderId") Integer senderId, @Param("receiverId") Integer receiverId);
    /**
     * 标记对方发给我的所有消息为已读
     */
    @Update("UPDATE message SET is_read = 1 WHERE sender_id = #{otherUserId} AND receiver_id = #{userId} AND is_read = 0")
    void markAllRead(@Param("userId") Integer userId, @Param("otherUserId") Integer otherUserId);
    /**
     * 标记已读
     */
    @Update("UPDATE message SET is_read = 1 WHERE id = #{id} AND receiver_id = #{userId}")
    void markRead(@Param("id") Integer id, @Param("userId") Integer userId);

}
