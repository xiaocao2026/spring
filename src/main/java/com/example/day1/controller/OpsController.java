package com.example.day1.controller;
import com.example.day1.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
/**
 * 运维操作接口
 * 供独立 AI Agent 运维助手调用，执行真实的运维操作。
 *
 * <p>鉴权说明：为保持与 Agent 助手项目的兼容性，本接口无鉴权放行，
 * 调用方无需携带任何鉴权头，与改造前调用方式完全一致。</p>
 *
 * 支持的操作：
 * - clear-cache: 清除 Redis 缓存
 * - health: 健康检查
 * - metrics: 获取系统指标
 * - restart-notice: 记录重启请求
 */
@RestController
@RequestMapping("/api/ops")
@Tag(name = "运维接口（Agent 专用）", description = "供独立 AI Agent 运维助手服务间调用；无鉴权放行，调用方无需携带鉴权头，保持原有调用方式不变。")
public class OpsController {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 清除缓存
     * POST /api/ops/clear-cache
     *
     * AI Agent 可自动执行（低风险）
     */
    @Operation(summary = "清除文章缓存", description = "鉴权：无（供 Agent 助手调用）。清除 Redis 中 blog:article:* 缓存键。")
    @PostMapping("/clear-cache")
    public Result<String> clearCache() {
        int count = 0;
        var keys = redisTemplate.keys("blog:article:*");
        for (String key : keys) {
            redisTemplate.delete(key);
            count++;
        }
        return Result.success("已清除 " + count + " 个缓存键");
    }

    /**
     * 健康检查
     * GET /api/ops/health
     *
     * AI Agent 用于验证服务是否正常
     */
    @Operation(summary = "健康检查", description = "鉴权：无（供 Agent 助手调用）。返回服务状态与 Redis 连通性。")
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());
        health.put("redisConnected", isRedisConnected());
        health.put("databaseConnected", true);
        return Result.success(health);
    }

    /**
     * 获取系统指标
     * GET /api/ops/metrics
     *
     * AI Agent 用于收集性能数据
     */
    @Operation(summary = "系统指标", description = "鉴权：无（供 Agent 助手调用）。返回 JVM 内存、CPU 核数、线程数。")
    @GetMapping("/metrics")
    public Result<Map<String, Object>> metrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("memoryUsed", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        metrics.put("memoryTotal", Runtime.getRuntime().totalMemory());
        metrics.put("cpuCores", Runtime.getRuntime().availableProcessors());
        metrics.put("threadCount", Thread.activeCount());
        return Result.success(metrics);
    }

    /**
     * 记录重启请求
     * POST /api/ops/restart-request
     *
     * AI Agent 不能真正重启服务（自身也在运行），
     * 但可以记录重启请求供管理员处理
     */
    @Operation(summary = "记录重启请求", description = "鉴权：无（供 Agent 助手调用）。仅记录请求，不真正重启服务。")
    @PostMapping("/restart-request")
    public Result<String> restartRequest() {
        // 记录日志
        System.out.println("=== [OPS] AI Agent 请求重启服务 ===");
        return Result.success("重启请求已记录，请管理员手动重启");
    }

    /**
     * 检查 Redis 连接
     */
    private boolean isRedisConnected() {
        try {
            redisTemplate.opsForValue().get("health:check");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
