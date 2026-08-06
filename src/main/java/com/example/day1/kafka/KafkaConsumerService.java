package com.example.day1.kafka;


import com.example.day1.service.ArticleLogService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class KafkaConsumerService {

    @Autowired
    private ArticleLogService articleLogService;

    // Jackson 的 JSON 解析工具
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 监听文章事件，根据不同的动作执行不同的逻辑
     */
    @KafkaListener(topics = "article-events", groupId = "blog-consumer-group")
    public void handleArticleEvent(String message) {
        System.out.println("【Kafka消费者】收到消息: " + message);
        try {
            // 解析 JSON 消息
            JsonNode json = objectMapper.readTree(message);
            String action = json.get("action").asText();
            String title = json.get("title").asText();
            Integer articleId = json.has("articleId") ? json.get("articleId").asInt() : null;
            String operator = json.has("operator") ? json.get("operator").asText() : "系统";
            // 记录操作日志到数据库
            articleLogService.save(articleId, action, title, operator);
            System.out.println("【Kafka消费者】已记录日志：" + action + " - " + title);
            // 根据动作类型，执行不同逻辑
            switch (action) {
                case "ARTICLE_CREATED":
                    handleArticleCreated(title);
                    break;
                case "ARTICLE_UPDATED":
                    handleArticleUpdated(title);
                    break;
                case "ARTICLE_DELETED":
                    handleArticleDeleted(title);
                    break;
                default:
                    System.out.println("【Kafka消费者】未知事件类型: " + action);
            }
        } catch (Exception e) {
            System.err.println("【Kafka消费者】消息处理失败: " + e.getMessage());
        }
    }

    // 处理文章创建事件
    private void handleArticleCreated(String title) {
        System.out.println("【业务处理】新文章发布通知已记录: " + title);
        // 实际场景可以：
        // 1. 发送邮件通知订阅者
        // 2. 推送消息到App
        // 3. 同步到搜索引擎（Elasticsearch）
        writeLog("ARTICLE_CREATED", title);
    }

    // 处理文章更新事件
    private void handleArticleUpdated(String title) {
        System.out.println("【业务处理】文章更新通知已记录: " + title);
        // 实际场景可以：
        // 1. 通知已收藏该文章的用户
        // 2. 清除CDN缓存
        writeLog("ARTICLE_UPDATED", title);
    }

    // 处理文章删除事件
    private void handleArticleDeleted(String title) {
        System.out.println("【业务处理】文章删除通知已记录: " + title);
        // 实际场景可以：
        // 1. 通知文章作者
        // 2. 删除关联的评论、点赞数据
        writeLog("ARTICLE_DELETED", title);
    }

    /**
     * 将事件写入日志文件（模拟异步处理）
     * 实际项目中可能是写入数据库或调用第三方API
     */
    private void writeLog(String action, String title) {
        String logEntry = String.format("[%s] %s - %s\n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                action,
                title);

        // 写入项目根目录下的 article_events.log 文件
        try (FileWriter writer = new FileWriter("article_events.log", true)) {
            writer.write(logEntry);
        } catch (IOException e) {
            System.err.println("【Kafka消费者】日志写入失败: " + e.getMessage());
        }
    }
}
