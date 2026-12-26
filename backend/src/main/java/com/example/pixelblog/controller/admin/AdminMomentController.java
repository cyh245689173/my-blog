package com.example.pixelblog.controller.admin;

import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.MomentQueryDTO;
import com.example.pixelblog.dto.request.MomentSaveRequest;
import com.example.pixelblog.dto.response.MomentVO;
import com.example.pixelblog.service.MomentService;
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
 * 后台朋友圈管理（仅 ADMIN）
 */
@Tag(name = "后台-朋友圈")
@RestController
@RequestMapping("/api/admin/moments")
@RequiredArgsConstructor
public class AdminMomentController {

    private final MomentService momentService;

    @Operation(summary = "动态列表（分页，时间倒序）")
    @GetMapping
    public RestResult<PageResult<MomentVO>> list(@Valid final MomentQueryDTO query) {
        return RestResult.success(momentService.pageMoments(query));
    }

    @Operation(summary = "发布动态")
    @PostMapping
    public RestResult<MomentVO> create(@Valid @RequestBody final MomentSaveRequest request) {
        return RestResult.success(momentService.createMoment(request));
    }

    @Operation(summary = "更新动态")
    @PutMapping("/{id}")
    public RestResult<MomentVO> update(@PathVariable final Long id,
                                       @Valid @RequestBody final MomentSaveRequest request) {
        return RestResult.success(momentService.updateMoment(id, request));
    }

    @Operation(summary = "删除动态")
    @DeleteMapping("/{id}")
    public RestResult<Void> delete(@PathVariable final Long id) {
        momentService.deleteMoment(id);
        return RestResult.success();
    }
}
