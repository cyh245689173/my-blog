package com.example.pixelblog.controller;

import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.ArticleQueryDTO;
import com.example.pixelblog.dto.response.ArchiveYearVO;
import com.example.pixelblog.dto.response.ArticleDetailVO;
import com.example.pixelblog.dto.response.ArticleListVO;
import com.example.pixelblog.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 文章公开接口
 */
@Tag(name = "文章")
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @Operation(summary = "文章列表（仅已发布；分页 + 关键词 / 分类 slug / 标签 slug 筛选）")
    @GetMapping
    public RestResult<PageResult<ArticleListVO>> list(@Valid final ArticleQueryDTO query) {
        return RestResult.success(articleService.pagePublished(query));
    }

    @Operation(summary = "文章归档（按年分组，年与文章均倒序）")
    @GetMapping("/archives")
    public RestResult<List<ArchiveYearVO>> archives() {
        return RestResult.success(articleService.listArchives());
    }

    @Operation(summary = "文章详情（按 slug；浏览量 +1；草稿或不存在返回 40400）")
    @GetMapping("/{slug}")
    public RestResult<ArticleDetailVO> detail(@PathVariable final String slug) {
        return RestResult.success(articleService.getPublishedBySlug(slug));
    }

    @Operation(summary = "文章 Markdown 原文（机器可读入口；草稿或不存在返回 40400）")
    @GetMapping(value = "/{slug}.md", produces = "text/markdown;charset=UTF-8")
    public String markdown(@PathVariable final String slug) {
        return articleService.getPublishedMarkdown(slug);
    }
}
