package com.example.pixelblog.controller;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.response.TagVO;
import com.example.pixelblog.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 标签公开接口
 */
@Tag(name = "标签")
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @Operation(summary = "标签列表（含每个标签下已发布文章数）")
    @GetMapping
    public RestResult<List<TagVO>> list() {
        return RestResult.success(tagService.listWithArticleCount());
    }
}
