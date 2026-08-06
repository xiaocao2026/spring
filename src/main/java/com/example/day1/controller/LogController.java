package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.ArticleLog;
import com.example.day1.service.ArticleLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@RestController
public class LogController {
    @Autowired
    private ArticleLogService articleLogService;

    @GetMapping("/logs")
    public Result<List<ArticleLog>> logs() {
        return Result.success(articleLogService.selectRecent());
    }
}
