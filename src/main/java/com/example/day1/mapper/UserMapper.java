package com.example.day1.mapper;

import com.example.day1.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
@Mapper
public interface UserMapper {
    // 根据用户名查找用户（登录时用）
    @Select("SELECT id, username, password, nickname, create_time FROM user WHERE username = #{username}")
    User selectByUsername(String username);

    // 注册新用户
    // #{username} 等会从 user 对象的对应属性取值
    @Insert("INSERT INTO user (username, password, nickname) VALUES (#{username}, #{password}, #{nickname})")
    void insert(User user);
}
