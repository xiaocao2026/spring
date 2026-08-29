package com.example.day1.service;

import com.example.day1.entity.User;
import com.example.day1.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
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
        user.setRole(1);  // 默认普通用户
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
}
