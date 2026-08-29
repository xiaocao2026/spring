package com.example.day1.mapper;

import com.example.day1.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 关注数据访问层
 * 使用 #{} 预编译防止 SQL 注入
 */
@Mapper
public interface FollowMapper {
    /**
     * 关注
     * INSERT IGNORE 依赖唯一索引防止重复关注
     */
    @Insert("INSERT IGNORE INTO user_follow (follower_id, followed_id) VALUES (#{followerId}, #{followedId})")
    void follow(@Param("followerId") Integer followerId, @Param("followedId") Integer followedId);

    /**
     * 取消关注
     */
    @Delete("DELETE FROM user_follow WHERE follower_id = #{followerId} AND followed_id = #{followedId}")
    void unfollow(@Param("followerId") Integer followerId, @Param("followedId") Integer followedId);

    /**
     * 检查是否已关注
     */
    @Select("SELECT COUNT(*) > 0 FROM user_follow WHERE follower_id = #{followerId} AND followed_id = #{followedId}")
    boolean isFollowing(@Param("followerId") Integer followerId, @Param("followedId") Integer followedId);

    /**
     * 关注数（我关注的人）
     */
    @Select("SELECT COUNT(*) FROM user_follow WHERE follower_id = #{userId}")
    int countFollowing(Integer userId);

    /**
     * 粉丝数（关注我的人）
     */
    @Select("SELECT COUNT(*) FROM user_follow WHERE followed_id = #{userId}")
    int countFollowers(Integer userId);
    /**
     * 查询用户关注的人列表
     */
    @Select("SELECT u.id, u.username, u.nickname, u.role, u.follow_list_visible " +
            "FROM user_follow f JOIN user u ON f.followed_id = u.id " +
            "WHERE f.follower_id = #{userId}")
    List<User> findFollowingList(Integer userId);

    /**
     * 查询用户粉丝列表
     */
    @Select("SELECT u.id, u.username, u.nickname, u.role, u.follow_list_visible " +
            "FROM user_follow f JOIN user u ON f.follower_id = u.id " +
            "WHERE f.followed_id = #{userId}")
    List<User> findFollowersList(Integer userId);
    /**
     * 查询互相关注列表
     * 互关 = A 关注 B 且 B 关注 A
     * SQL：先查我关注的人，再过滤出其中也关注我的人
     */
    @Select("SELECT u.id, u.username, u.nickname, u.avatar, u.role, u.follow_list_visible " +
            "FROM user_follow f1 " +
            "JOIN user_follow f2 ON f1.followed_id = f2.follower_id AND f1.follower_id = f2.followed_id " +
            "JOIN user u ON f1.followed_id = u.id " +
            "WHERE f1.follower_id = #{userId}")
    List<User> findMutualList(Integer userId);
}
