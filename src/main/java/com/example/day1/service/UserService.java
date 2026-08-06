package com.example.day1.service;

import com.example.day1.entity.User;
import com.example.day1.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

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
        User exist = userMapper.selectByUsername(username);
        if (exist != null) {
            return null;  // 用户名已存在
        }

        // 创建用户
        User user = new User();
        user.setUsername(username);
        // 密码加密存储！绝不能存明文
        user.setPassword(encoder.encode(password));
        user.setNickname(nickname);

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
        User user = userMapper.selectByUsername(username);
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
     * 根据ID查找用户
     */
    public User selectById(Integer id) {
        // 暂时简单实现，后面可以加缓存
        return null;  // 如果需要可以通过其他方式实现
    }

}
