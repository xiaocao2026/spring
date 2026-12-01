package com.example.day1.kafka;

import com.example.day1.service.ArticleLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class KafkaProducerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String TOPIC_ARTICLE_EVENTS = "article-events";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ArticleLogService articleLogService;

    /**
     * Kafka 开关。关闭时直接同步落库，不启动消息发送；
     * 防止本地无 Kafka 环境时异步发送超时导致操作日志丢失。
     */
    @Value("${blog.kafka.enabled:true}")
    private boolean kafkaEnabled;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 发送消息到指定 Topic
     */
    public void sendMessage(String topic, String message) {
        kafkaTemplate.send(topic, message);
        LOGGER.info("【Kafka生产者】发送消息到 Topic[{}]：{}", topic, message);
    }

    /**
     * 发送文章事件。
     * Kafka 关闭、序列化失败或发送失败时，降级为同步写入 article_log，保证操作日志不丢失。
     */
    public void sendArticleEvent(String action, Integer articleId, String title, String operator) {
        if (!kafkaEnabled) {
            recordLogDirectly(articleId, action, title, operator, "Kafka 已关闭");
            return;
        }

        Map<String, Object> event = new HashMap<>(8);
        event.put("action", action);
        event.put("articleId", articleId);
        event.put("title", title);
        event.put("operator", operator);
        event.put("time", LocalDateTime.now().toString());

        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC_ARTICLE_EVENTS, message).whenComplete((result, throwable) -> {
                if (throwable != null) {
                    recordLogDirectly(articleId, action, title, operator, "Kafka 发送失败");
                    LOGGER.error("【Kafka生产者】消息发送失败，已降级落库：{}", throwable.getMessage());
                }
            });
            LOGGER.info("【Kafka生产者】已提交文章事件：{} - {}", action, title);
        } catch (Exception e) {
            recordLogDirectly(articleId, action, title, operator, "Kafka 消息序列化失败");
            LOGGER.error("【Kafka生产者】消息序列化失败，已降级落库：{}", e.getMessage());
        }
    }

    /**
     * 降级路径：绕过消息队列，直接同步记录文章操作日志
     */
    private void recordLogDirectly(Integer articleId, String action, String title, String operator, String reason) {
        articleLogService.save(articleId, action, title, operator);
        LOGGER.info("【降级保护】{}，文章操作日志已同步落库：{} - {}", reason, action, title);
    }
}
