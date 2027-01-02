package com.example.pixelblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.dto.request.PlanQueryDTO;
import com.example.pixelblog.dto.request.PlanSaveRequest;
import com.example.pixelblog.dto.response.PlanVO;
import com.example.pixelblog.entity.Plan;

/**
 * 管理端计划服务
 */
public interface PlanService extends IService<Plan> {

    /**
     * 计划分页（可按类型筛选；未完成在前，其次创建时间倒序）
     */
    PageResult<PlanVO> pagePlans(PlanQueryDTO query);

    PlanVO createPlan(PlanSaveRequest request);

    PlanVO updatePlan(Long id, PlanSaveRequest request);

    void deletePlan(Long id);

    /**
     * 标记完成（记录完成时间；已完成则忽略不刷新）
     */
    void completePlan(Long id);

    /**
     * 取消完成（清空完成时间；未完成则忽略）
     */
    void uncompletePlan(Long id);
}
