package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pixelblog.common.constant.PlanTypeConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.PlanQueryDTO;
import com.example.pixelblog.dto.request.PlanSaveRequest;
import com.example.pixelblog.dto.response.PlanVO;
import com.example.pixelblog.entity.Plan;
import com.example.pixelblog.mapper.PlanMapper;
import com.example.pixelblog.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 管理端计划服务实现
 */
@Service
@RequiredArgsConstructor
public class PlanServiceImpl extends ServiceImpl<PlanMapper, Plan> implements PlanService {

    private static final String PLAN_NOT_FOUND = "计划不存在";

    @Override
    public PageResult<PlanVO> pagePlans(final PlanQueryDTO query) {
        final LambdaQueryWrapper<Plan> wrapper = new LambdaQueryWrapper<Plan>()
                // 未完成在前（MySQL 升序时 NULL 排最前），完成时间升序，其次创建时间倒序
                .orderByAsc(Plan::getCompletedAt)
                .orderByDesc(Plan::getCreatedAt)
                .orderByDesc(Plan::getId);
        if (StringUtils.hasText(query.getType())) {
            wrapper.eq(Plan::getType, query.getType().trim());
        }
        final Page<Plan> result = page(new Page<>(query.pageOrDefault(), query.sizeOrDefault()), wrapper);
        return PageResult.of(result, this::toVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlanVO createPlan(final PlanSaveRequest request) {
        validateType(request.getType());
        final Plan plan = new Plan();
        applyRequest(plan, request);
        save(plan);
        return toVO(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlanVO updatePlan(final Long id, final PlanSaveRequest request) {
        validateType(request.getType());
        final Plan plan = getById(id);
        if (plan == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, PLAN_NOT_FOUND);
        }
        applyRequest(plan, request);
        // 全量实体更新：detail 为 ALWAYS 策略字段，部分实体更新会误清空
        updateById(plan);
        return toVO(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlan(final Long id) {
        final Plan plan = getById(id);
        if (plan == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, PLAN_NOT_FOUND);
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completePlan(final Long id) {
        final Plan plan = getById(id);
        if (plan == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, PLAN_NOT_FOUND);
        }
        if (plan.getCompletedAt() == null) {
            // 精确更新单列：completedAt 为 ALWAYS 策略字段，部分实体 updateById 会误清空 detail
            update(new LambdaUpdateWrapper<Plan>()
                    .eq(Plan::getId, id)
                    .set(Plan::getCompletedAt, LocalDateTime.now()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uncompletePlan(final Long id) {
        final Plan plan = getById(id);
        if (plan == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, PLAN_NOT_FOUND);
        }
        if (plan.getCompletedAt() != null) {
            update(new LambdaUpdateWrapper<Plan>()
                    .eq(Plan::getId, id)
                    .set(Plan::getCompletedAt, null));
        }
    }

    private void validateType(final String type) {
        if (!PlanTypeConstants.isAllowed(type)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "计划类型不合法，仅支持 YEAR / MONTH / WEEK / DAY");
        }
    }

    private void applyRequest(final Plan plan, final PlanSaveRequest request) {
        plan.setType(request.getType().trim().toUpperCase());
        plan.setTitle(request.getTitle().trim());
        plan.setDetail(StringUtils.hasText(request.getDetail()) ? request.getDetail().trim() : null);
    }

    private PlanVO toVO(final Plan plan) {
        return PlanVO.builder()
                .id(plan.getId())
                .type(plan.getType())
                .title(plan.getTitle())
                .detail(plan.getDetail())
                .completedAt(plan.getCompletedAt())
                .createdAt(plan.getCreatedAt())
                .build();
    }
}
