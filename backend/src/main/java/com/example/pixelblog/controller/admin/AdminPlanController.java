package com.example.pixelblog.controller.admin;

import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.PlanQueryDTO;
import com.example.pixelblog.dto.request.PlanSaveRequest;
import com.example.pixelblog.dto.response.PlanVO;
import com.example.pixelblog.service.PlanService;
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
 * 后台计划管理（仅 ADMIN）
 */
@Tag(name = "后台-计划")
@RestController
@RequestMapping("/api/admin/plans")
@RequiredArgsConstructor
public class AdminPlanController {

    private final PlanService planService;

    @Operation(summary = "计划列表（分页，可按类型筛选；未完成在前）")
    @GetMapping
    public RestResult<PageResult<PlanVO>> list(@Valid final PlanQueryDTO query) {
        return RestResult.success(planService.pagePlans(query));
    }

    @Operation(summary = "新建计划（年 / 月 / 周 / 日）")
    @PostMapping
    public RestResult<PlanVO> create(@Valid @RequestBody final PlanSaveRequest request) {
        return RestResult.success(planService.createPlan(request));
    }

    @Operation(summary = "更新计划")
    @PutMapping("/{id}")
    public RestResult<PlanVO> update(@PathVariable final Long id,
                                     @Valid @RequestBody final PlanSaveRequest request) {
        return RestResult.success(planService.updatePlan(id, request));
    }

    @Operation(summary = "删除计划")
    @DeleteMapping("/{id}")
    public RestResult<Void> delete(@PathVariable final Long id) {
        planService.deletePlan(id);
        return RestResult.success();
    }

    @Operation(summary = "标记完成（记录完成时间；已完成则忽略）")
    @PutMapping("/{id}/complete")
    public RestResult<Void> complete(@PathVariable final Long id) {
        planService.completePlan(id);
        return RestResult.success();
    }

    @Operation(summary = "取消完成（清空完成时间）")
    @PutMapping("/{id}/uncomplete")
    public RestResult<Void> uncomplete(@PathVariable final Long id) {
        planService.uncompletePlan(id);
        return RestResult.success();
    }
}
