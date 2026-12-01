package com.example.day1.mapper;

import com.example.day1.entity.User;

import org.apache.ibatis.annotations.*;

import java.util.List;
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

    /**
     * 查询所有正常状态用户 ID，供管理员发布公告时广播站内通知。
     * 禁用用户收不到公告通知，但启用后仍可在公告列表查看历史公告。
     */
    @Select("SELECT id FROM user WHERE status = 1 ORDER BY id")
    List<Integer> findAllActiveUserIds();

    /**
     * 查询用户账号状态，供 JWT 拦截器实时校验禁用用户。
     * 独立轻量查询：即使尚未执行 status 字段迁移，也不影响登录等原有功能。
     *
     * @return 1=正常 0=禁用，用户不存在返回 null
     */
    @Select("SELECT status FROM user WHERE id = #{id}")
    Integer findStatusById(Integer id);

    /**
     * 管理员：禁用或启用用户
     *
     * @return 受影响行数，用于判断用户是否存在
     */
    @Update("UPDATE user SET status = #{status} WHERE id = #{userId}")
    int updateStatus(@Param("userId") Integer userId, @Param("status") Integer status);

    /**
     * 管理员：分页查询用户列表
     * 关键：绝不查询 password 字段，避免密码哈希泄露到前端
     */
    @Select("SELECT id, username, nickname, role, status, follow_list_visible, avatar, create_time " +
            "FROM user ORDER BY id LIMIT #{offset}, #{size}")
    List<User> findAllUsers(@Param("offset") int offset, @Param("size") int size);

    /**
     * 管理员：修改用户角色
     * @return 受影响行数，用于判断用户是否存在
     */
    @Update("UPDATE user SET role = #{role} WHERE id = #{userId}")
    int updateRole(@Param("userId") Integer userId, @Param("role") Integer role);
}
