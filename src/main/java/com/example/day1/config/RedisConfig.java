package com.example.day1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;


@Configuration  // 告诉Spring：这是一个配置类
public class RedisConfig {
    // @Bean 表示把这个方法的返回值交给Spring容器管理
    // 当我们需要用 RedisTemplate 时，Spring会自动注入这个我们配置好的实例
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Key 用字符串序列化（人可读）
        template.setKeySerializer(new StringRedisSerializer());
        // Hash 的 Key 也用字符串序列化
        template.setHashKeySerializer(new StringRedisSerializer());
        // Value 用 JSON 序列化（对象自动转JSON，人可读）
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        // Hash 的 Value 也用 JSON 序列化
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());

        return template;
    }
}
