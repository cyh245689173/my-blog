package com.example.pixelblog.controller;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.response.CategoryVO;
import com.example.pixelblog.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分类公开接口
 */
@Tag(name = "分类")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "分类列表（含每个分类下已发布文章数）")
    @GetMapping
    public RestResult<List<CategoryVO>> list() {
        return RestResult.success(categoryService.listWithArticleCount());
    }
}
