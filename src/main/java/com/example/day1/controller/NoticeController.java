package com.example.day1.controller;

import com.example.day1.common.Result;
import com.example.day1.entity.Notice;
import com.example.day1.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 平台公告查询接口：所有登录用户（含管理员）均可查看，游客需先登录。
 *
 * <p>发布与删除由 {@code /api/admin/notices} 提供，普通用户无写权限。</p>
 */
@RestController
@RequestMapping("/api/notices")
@Tag(name = "平台公告", description = "所有登录用户可查看平台公告；发布/删除仅管理员可用。")
@SecurityRequirement(name = "UserToken")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @Operation(summary = "查看平台公告", description = "鉴权：需登录。按发布时间倒序返回最近公告，默认 20 条、最多 50 条。")
    @GetMapping
    public Result<List<Notice>> list(@RequestParam(defaultValue = "20") int limit) {
        return Result.success(noticeService.findRecent(limit));
    }
}
