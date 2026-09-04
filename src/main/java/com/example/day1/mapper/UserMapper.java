package com.example.day1.mapper;

import com.example.day1.entity.User;

import org.apache.ibatis.annotations.*;
/**
 * 用户数据访问层
 */
@Mapper
public interface UserMapper {
    /**
     * 按用户名查用户（登录用，包含密码）
     */
    @Select("SELECT id, username, password, nickname, role, follow_list_visible, avatar, create_time " +
            "FROM user WHERE username = #{username}")
    User findByUsername(String username);

    /**
     * 插入新用户
     * avatar 默认为空字符串
     */
    @Insert("INSERT INTO user (username, password, nickname, role, follow_list_visible, avatar) " +
            "VALUES (#{username}, #{password}, #{nickname}, 1, 1, '')")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    /**
     * 按ID查用户（公开信息，不含密码）
     * 关键：必须查询 avatar 字段
     */
    @Select("SELECT id, username, nickname, role, follow_list_visible, avatar, create_time " +
            "FROM user WHERE id = #{id}")
    User findById(Integer id);

    /**
     * 更新关注列表可见性
     */
    @Update("UPDATE user SET follow_list_visible = #{visible} WHERE id = #{userId}")
    void updateFollowListVisible(@Param("userId") Integer userId, @Param("visible") Integer visible);

    /**
     * 更新头像
     * avatar 字段类型为 LONGTEXT，可存 Base64 图片
     */
    @Update("UPDATE user SET avatar = #{avatar} WHERE id = #{userId}")
    void updateAvatar(@Param("userId") Integer userId, @Param("avatar") String avatar);

    /**
     * 更新昵称
     */
    @Update("UPDATE user SET nickname = #{nickname} WHERE id = #{userId}")
    void updateNickname(@Param("userId") Integer userId, @Param("nickname") String nickname);

    /**
     * 更新密码
     */
    @Update("UPDATE user SET password = #{password} WHERE id = #{userId}")
    void updatePassword(@Param("userId") Integer userId, @Param("password") String password);

    /**
     * 注销账号
     */
    @Delete("DELETE FROM user WHERE id = #{userId}")
    void deleteAccount(Integer userId);
    //aiagent统计
    @Select("SELECT COUNT(*) FROM user")
    int countAllUsers();
}
