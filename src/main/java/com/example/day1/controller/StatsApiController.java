package com.example.day1.controller;
import com.example.day1.common.Result;
import com.example.day1.mapper.ArticleMapper;
import com.example.day1.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 统计数据 API（供 AI Agent 调用）
 * 只读接口，返回系统统计数据。
 *
 * <p>鉴权说明：为保持与 Agent 助手项目的兼容性，本接口无鉴权放行，
 * 调用方无需携带任何鉴权头。</p>
 */
@RestController
@Tag(name = "统计接口（Agent 专用）", description = "供独立 AI Agent 运维助手调用；无鉴权放行，调用方无需携带鉴权头，保持原有调用方式不变。")
public class StatsApiController {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 获取系统统计数据
     */
    @Operation(summary = "系统统计概览", description = "鉴权：无（供 Agent 助手调用）。返回用户/文章/评论总数。")
    @GetMapping("/api/stats/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userMapper.countAllUsers());
        stats.put("totalArticles", articleMapper.countAllArticles());
        stats.put("publicArticles", articleMapper.countPublicArticles());
        stats.put("todayArticles", articleMapper.countTodayArticles());
        stats.put("totalComments", articleMapper.countTotalComments());
        return Result.success(stats);
    }

    /**
     * 获取最近系统日志（真实日志）
     * GET /api/stats/logs?lines=30
     */
    @Operation(summary = "读取最近系统日志", description = "鉴权：无（供 Agent 助手调用）。lines 为读取的末尾行数。")
    @GetMapping("/api/stats/logs")
    public Result<List<String>> getRecentLogs(@RequestParam(defaultValue = "30") int lines) {
        List<String> logs = new ArrayList<>();
        try {
            String logPath = "logs/blog.log";
            BufferedReader reader = new BufferedReader(new FileReader(logPath));
            String line;
            List<String> allLines = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                allLines.add(line);
            }
            reader.close();

            int start = Math.max(0, allLines.size() - lines);
            for (int i = start; i < allLines.size(); i++) {
                logs.add(allLines.get(i));
            }
        } catch (Exception e) {
            logs.add("日志读取失败：" + e.getMessage());
        }
        return Result.success(logs);
    }
}
