package com.example.pixelblog.controller.admin;

import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.AdminArticleQueryDTO;
import com.example.pixelblog.dto.request.ArticleSaveRequest;
import com.example.pixelblog.dto.response.AdminArticleDetailVO;
import com.example.pixelblog.dto.response.AdminArticleListVO;
import com.example.pixelblog.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台文章管理（仅 ADMIN）
 */
@Tag(name = "后台-文章")
@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
public class AdminArticleController {

    private final ArticleService articleService;

    @Operation(summary = "文章列表（含草稿；可按关键词 / 状态 / 分类筛选）")
    @GetMapping
    public RestResult<PageResult<AdminArticleListVO>> list(@Valid final AdminArticleQueryDTO query) {
        return RestResult.success(articleService.pageAdmin(query));
    }

    @Operation(summary = "文章详情（编辑回显，含 Markdown 原文与标签 ID）")
    @GetMapping("/{id}")
    public RestResult<AdminArticleDetailVO> detail(@PathVariable final Long id) {
        return RestResult.success(articleService.getAdminDetail(id));
    }

    @Operation(summary = "创建文章（服务端渲染并清洗正文；slug 冲突返回 40900）")
    @PostMapping
    public RestResult<AdminArticleDetailVO> create(@Valid @RequestBody final ArticleSaveRequest request) {
        return RestResult.success(articleService.createArticle(request));
    }

    @Operation(summary = "更新文章")
    @PutMapping("/{id}")
    public RestResult<AdminArticleDetailVO> update(@PathVariable final Long id,
                                                   @Valid @RequestBody final ArticleSaveRequest request) {
        return RestResult.success(articleService.updateArticle(id, request));
    }

    @Operation(summary = "删除文章（逻辑删除）")
    @DeleteMapping("/{id}")
    public RestResult<Void> delete(@PathVariable final Long id) {
        articleService.deleteArticle(id);
        return RestResult.success();
    }

    @Operation(summary = "置顶文章（记录置顶时间，多篇置顶按置顶时间倒序展示）")
    @PutMapping("/{id}/pin")
    public RestResult<Void> pin(@PathVariable final Long id) {
        articleService.pinArticle(id);
        return RestResult.success();
    }

    @Operation(summary = "取消置顶")
    @PutMapping("/{id}/unpin")
    public RestResult<Void> unpin(@PathVariable final Long id) {
        articleService.unpinArticle(id);
        return RestResult.success();
    }
}
