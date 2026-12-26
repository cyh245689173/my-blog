package com.example.pixelblog.controller;

import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.MomentQueryDTO;
import com.example.pixelblog.dto.response.MomentVO;
import com.example.pixelblog.service.MomentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 朋友圈公开接口
 */
@Tag(name = "朋友圈")
@RestController
@RequestMapping("/api/moments")
@RequiredArgsConstructor
public class MomentController {

    private final MomentService momentService;

    @Operation(summary = "朋友圈时间轴（按发布时间倒序分页）")
    @GetMapping
    public RestResult<PageResult<MomentVO>> list(@Valid final MomentQueryDTO query) {
        return RestResult.success(momentService.pageMoments(query));
    }
}
