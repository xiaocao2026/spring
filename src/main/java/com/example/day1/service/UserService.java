package com.example.day1.service;

import com.example.day1.common.Roles;
import com.example.day1.entity.User;
import com.example.day1.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * 用户业务逻辑层
 */
@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;
    // 密码加密器，BCrypt 是目前最常用的密码哈希算法
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    /**
     * 注册
     * @param username 用户名
     * @param password 明文密码
     * @param nickname 昵称
     * @return 注册成功返回用户信息，失败（用户名已存在）返回 null
     */
    public User register(String username, String password, String nickname) {
        // 先检查用户名是否已存在
        User exist = userMapper.findByUsername(username);
        if (exist != null) {
            return null;  // 用户名已存在
        }

        // 创建用户
        User user = new User();
        user.setUsername(username);
        // 密码加密存储！绝不能存明文
        user.setPassword(encoder.encode(password));
        user.setNickname(nickname);
        // 注册只能成为普通用户；管理员由数据库或管理接口赋予，杜绝自助提权
        user.setRole(Roles.USER);
        user.setFollowListVisible(1);  // 默认公开
        userMapper.insert(user);
        return user;
    }
    /**
     * 登录验证
     * @param username 用户名
     * @param password 明文密码
     * @return 验证成功返回用户对象，失败返回 null
     */
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return null;  // 用户不存在
        }

        // 用 BCrypt 比对明文密码和数据库里的密文
        // encoder.matches(明文, 密文) 返回 true/false
        if (encoder.matches(password, user.getPassword())) {
            return user;  // 密码正确
        }
        return null;  // 密码错误
    }
    /**
     * 按ID查用户公开信息（不含密码）
     */
    public User  findPublicProfile(Integer id) {
        return userMapper.findById(id);
    }
    /**
     * 更新关注列表可见性
     */
    public void updateFollowListVisible(Integer userId, Integer visible) {
        userMapper.updateFollowListVisible(userId, visible);
    }
    /**
     * 更新头像
     */
    public void updateAvatar(Integer userId, String avatar) {
        userMapper.updateAvatar(userId, avatar);
    }

    /**
     * 更新昵称
     */
    public void updateNickname(Integer userId, String nickname) {
        userMapper.updateNickname(userId, nickname);
    }

    /**
     * 修改密码
     * @return 是否修改成功
     */
    public boolean updatePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        // 验证旧密码
        if (!encoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        userMapper.updatePassword(userId, encoder.encode(newPassword));
        return true;
    }

    /**
     * 注销账号
     */
    public void deleteAccount(Integer userId) {
        userMapper.deleteAccount(userId);
    }

    // ==================== 角色与管理员相关 ====================

    /**
     * 查询用户角色（供 RoleAspect 实时鉴权使用，不返回密码）
     */
    public Integer findRoleById(Integer userId) {
        User user = userMapper.findById(userId);
        return user == null ? null : user.getRole();
    }

    /**
     * 管理员：分页查询用户列表（不含密码）
     */
    public List<User> findAllUsers(int offset, int size) {
        return userMapper.findAllUsers(offset, size);
    }

    /**
     * 管理员：修改用户角色
     * @return 是否修改成功（角色值非法或用户不存在返回 false）
     */
    public boolean updateRole(Integer userId, Integer role) {
        if (role == null || (role != Roles.USER && role != Roles.ADMIN)) {
            return false;
        }
        return userMapper.updateRole(userId, role) > 0;
    }

    /**
     * 用户总数（管理端分页用）
     */
    public int countUsers() {
        return userMapper.countAllUsers();
    }

    /**
     * 查询用户账号状态，供 JWT 拦截器校验禁用用户。
     *
     * @return null 表示用户不存在或尚未执行 status 字段迁移
     */
    public Integer findStatusById(Integer userId) {
        if (userId == null) {
            return null;
        }
        return userMapper.findStatusById(userId);
    }

    /**
     * 管理员：禁用或启用用户。
     *
     * @return 用户不存在返回 false
     */
    public boolean updateStatus(Integer userId, Integer status) {
        if (status == null || (status != com.example.day1.common.UserStatus.NORMAL
                && status != com.example.day1.common.UserStatus.DISABLED)) {
            return false;
        }
        return userMapper.updateStatus(userId, status) > 0;
    }
}
