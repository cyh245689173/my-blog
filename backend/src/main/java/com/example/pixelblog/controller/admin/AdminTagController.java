package com.example.pixelblog.controller.admin;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.TagSaveRequest;
import com.example.pixelblog.dto.response.TagVO;
import com.example.pixelblog.service.TagService;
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

import java.util.List;

/**
 * 后台标签管理（仅 ADMIN）
 */
@Tag(name = "后台-标签")
@RestController
@RequestMapping("/api/admin/tags")
@RequiredArgsConstructor
public class AdminTagController {

    private final TagService tagService;

    @Operation(summary = "标签列表（含文章数）")
    @GetMapping
    public RestResult<List<TagVO>> list() {
        return RestResult.success(tagService.listWithArticleCount());
    }

    @Operation(summary = "创建标签（名称 / slug 重复返回 40900）")
    @PostMapping
    public RestResult<TagVO> create(@Valid @RequestBody final TagSaveRequest request) {
        return RestResult.success(tagService.createTag(request));
    }

    @Operation(summary = "更新标签")
    @PutMapping("/{id}")
    public RestResult<TagVO> update(@PathVariable final Long id,
                                    @Valid @RequestBody final TagSaveRequest request) {
        return RestResult.success(tagService.updateTag(id, request));
    }

    @Operation(summary = "删除标签（同时清理文章-标签关联）")
    @DeleteMapping("/{id}")
    public RestResult<Void> delete(@PathVariable final Long id) {
        tagService.deleteTag(id);
        return RestResult.success();
    }
}
