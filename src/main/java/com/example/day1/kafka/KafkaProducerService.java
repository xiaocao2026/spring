package com.example.day1.kafka;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
@Service
public class KafkaProducerService {

    // KafkaTemplate 是 Spring Kafka 提供的模板类
    // 类似于 RestTemplate（发HTTP请求）、RedisTemplate（操作Redis）
    // 它帮我们封装了连接、发送、序列化等细节
    @Autowired
    private  KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 发送消息到指定 Topic
    public void sendMessage(String topic, String message) {
        // send 方法异步发送，返回一个 CompletableFuture
        // 第一个参数是 Topic 名，第二个参数是消息内容
        kafkaTemplate.send(topic, message);
        System.out.println("【Kafka生产者】发送消息到 Topic[" + topic + "]：" + message);
    }
    // 发送文章事件（带完整信息）
    public void sendArticleEvent(String action, Integer articleId, String title, String operator) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("action", action);
            event.put("articleId", articleId);
            event.put("title", title);
            event.put("operator", operator);
            event.put("time", LocalDateTime.now().toString());

            String message = objectMapper.writeValueAsString(event);
            sendMessage("article-events", message);
        } catch (Exception e) {
            System.err.println("【Kafka生产者】消息序列化失败：" + e.getMessage());
        }
    }
//    // 发送文章通知（专门的方法）
//    public void sendArticleNotification(String action, String articleTitle) {
//        String message = "文章操作：" + action + "，标题：《" + articleTitle + "》，时间：" + System.currentTimeMillis();
//        sendMessage("article-topic", message);
//    }
}