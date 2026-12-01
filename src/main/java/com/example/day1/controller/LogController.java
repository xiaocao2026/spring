package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.ArticleLog;
import com.example.day1.service.ArticleLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@RestController
@Tag(name = "文章日志接口", description = "文章操作审计日志查询。管理端完整视图见「管理员接口」下的 article-logs。")
public class LogController {
    @Autowired
    private ArticleLogService articleLogService;

    @GetMapping("/logs")
    public Result<List<ArticleLog>> logs() {
        return Result.success(articleLogService.selectRecent());
    }
}
