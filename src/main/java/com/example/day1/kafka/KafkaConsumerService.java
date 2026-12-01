package com.example.day1.kafka;

import com.example.day1.service.ArticleLogService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 文章事件消费者。
 * 仅在 blog.kafka.enabled=true 时注册，避免本地无 Kafka 环境时监听器持续重连刷屏。
 */
@Service
@ConditionalOnProperty(prefix = "blog.kafka", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KafkaConsumerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaConsumerService.class);

    @Autowired
    private ArticleLogService articleLogService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 监听文章事件，根据不同的动作执行不同的逻辑
     */
    @KafkaListener(topics = "article-events", groupId = "blog-consumer-group")
    public void handleArticleEvent(String message) {
        LOGGER.info("【Kafka消费者】收到消息: {}", message);
        try {
            JsonNode json = objectMapper.readTree(message);
            String action = json.get("action").asText();
            String title = json.get("title").asText();
            Integer articleId = json.has("articleId") ? json.get("articleId").asInt() : null;
            String operator = json.has("operator") ? json.get("operator").asText() : "系统";

            // 记录操作日志到数据库
            articleLogService.save(articleId, action, title, operator);
            LOGGER.info("【Kafka消费者】已记录日志：{} - {}", action, title);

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
                    LOGGER.info("【Kafka消费者】未知事件类型: {}", action);
            }
        } catch (Exception e) {
            LOGGER.error("【Kafka消费者】消息处理失败：{}", e.getMessage());
        }
    }

    private void handleArticleCreated(String title) {
        LOGGER.info("【业务处理】新文章发布通知已记录: {}", title);
        writeLog("ARTICLE_CREATED", title);
    }

    private void handleArticleUpdated(String title) {
        LOGGER.info("【业务处理】文章更新通知已记录: {}", title);
        writeLog("ARTICLE_UPDATED", title);
    }

    private void handleArticleDeleted(String title) {
        LOGGER.info("【业务处理】文章删除通知已记录: {}", title);
        writeLog("ARTICLE_DELETED", title);
    }

    /**
     * 将事件写入日志文件（模拟异步处理）
     */
    private void writeLog(String action, String title) {
        String logEntry = String.format("[%s] %s - %s%n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                action,
                title);

        try (FileWriter writer = new FileWriter("article_events.log", true)) {
            writer.write(logEntry);
        } catch (IOException e) {
            LOGGER.error("【Kafka消费者】日志写入失败：{}", e.getMessage());
        }
    }
}
