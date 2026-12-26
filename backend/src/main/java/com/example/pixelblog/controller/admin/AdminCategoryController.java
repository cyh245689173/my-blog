package com.example.pixelblog.controller.admin;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.CategorySaveRequest;
import com.example.pixelblog.dto.response.CategoryVO;
import com.example.pixelblog.service.CategoryService;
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
 * 后台分类管理（仅 ADMIN）
 */
@Tag(name = "后台-分类")
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "分类列表（含文章数）")
    @GetMapping
    public RestResult<List<CategoryVO>> list() {
        return RestResult.success(categoryService.listWithArticleCount());
    }

    @Operation(summary = "创建分类（名称 / slug 重复返回 40900）")
    @PostMapping
    public RestResult<CategoryVO> create(@Valid @RequestBody final CategorySaveRequest request) {
        return RestResult.success(categoryService.createCategory(request));
    }

    @Operation(summary = "更新分类")
    @PutMapping("/{id}")
    public RestResult<CategoryVO> update(@PathVariable final Long id,
                                         @Valid @RequestBody final CategorySaveRequest request) {
        return RestResult.success(categoryService.updateCategory(id, request));
    }

    @Operation(summary = "删除分类（分类下仍有文章时返回 40900）")
    @DeleteMapping("/{id}")
    public RestResult<Void> delete(@PathVariable final Long id) {
        categoryService.deleteCategory(id);
        return RestResult.success();
    }
}
