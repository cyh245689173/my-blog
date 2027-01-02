package com.example.pixelblog.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.pixelblog.common.constant.PlanTypeConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.PlanQueryDTO;
import com.example.pixelblog.dto.request.PlanSaveRequest;
import com.example.pixelblog.dto.response.PlanVO;
import com.example.pixelblog.entity.Plan;
import com.example.pixelblog.mapper.PlanMapper;
import com.example.pixelblog.service.impl.PlanServiceImpl;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {

    @Mock
    private PlanMapper planMapper;

    private PlanServiceImpl planService;

    @BeforeEach
    void setUp() {
        planService = new PlanServiceImpl();
        ReflectionTestUtils.setField(planService, "baseMapper", planMapper);
        // 初始化 MyBatis-Plus Lambda 元数据缓存（LambdaUpdateWrapper 依赖）
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Plan.class);
    }

    @Test
    void createPlan_whenValid_shouldInsertAndReturnVO() {
        when(planMapper.insert(any(Plan.class))).thenAnswer(invocation -> {
            final Plan plan = invocation.getArgument(0);
            plan.setId(10L);
            return 1;
        });

        final PlanVO vo = planService.createPlan(saveRequest(PlanTypeConstants.YEAR, "完成年度目标"));

        assertThat(vo.getId()).isEqualTo(10L);
        assertThat(vo.getType()).isEqualTo(PlanTypeConstants.YEAR);
        assertThat(vo.getTitle()).isEqualTo("完成年度目标");
        assertThat(vo.getDetail()).isEqualTo("坚持就是胜利");
        assertThat(vo.getCompletedAt()).isNull();
    }

    @Test
    void createPlan_whenTypeInvalid_shouldThrowBadRequest() {
        assertThatThrownBy(() -> planService.createPlan(saveRequest("SEASON", "季度计划")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode()));
        verify(planMapper, never()).insert(any(Plan.class));
    }

    @Test
    void updatePlan_whenNotExists_shouldThrowNotFound() {
        when(planMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> planService.updatePlan(99L, saveRequest(PlanTypeConstants.DAY, "晨跑")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(planMapper, never()).updateById(any(Plan.class));
    }

    @Test
    void updatePlan_whenExists_shouldUpdateAndClearBlankDetail() {
        final Plan existing = existingPlan();
        when(planMapper.selectById(10L)).thenReturn(existing);
        when(planMapper.updateById(any(Plan.class))).thenReturn(1);
        final PlanSaveRequest request = saveRequest(PlanTypeConstants.DAY, "新标题");
        request.setDetail("   ");

        final PlanVO vo = planService.updatePlan(10L, request);

        assertThat(vo.getTitle()).isEqualTo("新标题");
        assertThat(vo.getDetail()).isNull();
        verify(planMapper).updateById(existing);
    }

    @Test
    void deletePlan_whenNotExists_shouldThrowNotFound() {
        when(planMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> planService.deletePlan(99L))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(planMapper, never()).deleteById(any(Serializable.class));
    }

    @Test
    void deletePlan_whenExists_shouldRemoveById() {
        when(planMapper.selectById(10L)).thenReturn(existingPlan());

        planService.deletePlan(10L);

        verify(planMapper).deleteById(10L);
    }

    @Test
    void completePlan_whenNotCompleted_shouldSetCompletedAt() {
        when(planMapper.selectById(10L)).thenReturn(existingPlan());
        when(planMapper.update(isNull(), any())).thenReturn(1);

        planService.completePlan(10L);

        // 精确更新单列，禁止部分实体 updateById（会误清空 ALWAYS 字段）
        verify(planMapper).update(isNull(), any());
        verify(planMapper, never()).updateById(any(Plan.class));
    }

    @Test
    void completePlan_whenAlreadyCompleted_shouldSkip() {
        final Plan done = existingPlan();
        done.setCompletedAt(LocalDateTime.of(2027, 1, 1, 9, 0));
        when(planMapper.selectById(10L)).thenReturn(done);

        planService.completePlan(10L);

        verify(planMapper, never()).update(any(), any());
        verify(planMapper, never()).updateById(any(Plan.class));
    }

    @Test
    void uncompletePlan_whenCompleted_shouldClearCompletedAt() {
        final Plan done = existingPlan();
        done.setCompletedAt(LocalDateTime.of(2027, 1, 1, 9, 0));
        when(planMapper.selectById(10L)).thenReturn(done);
        when(planMapper.update(isNull(), any())).thenReturn(1);

        planService.uncompletePlan(10L);

        verify(planMapper).update(isNull(), any());
        verify(planMapper, never()).updateById(any(Plan.class));
    }

    @Test
    void uncompletePlan_whenNotCompleted_shouldSkip() {
        when(planMapper.selectById(10L)).thenReturn(existingPlan());

        planService.uncompletePlan(10L);

        verify(planMapper, never()).update(any(), any());
        verify(planMapper, never()).updateById(any(Plan.class));
    }

    @Test
    void pagePlans_shouldMapPageToVOs() {
        final Page<Plan> mockPage = new Page<>(1, 10);
        mockPage.setRecords(List.of(existingPlan()));
        mockPage.setTotal(1);
        when(planMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        final PlanQueryDTO query = new PlanQueryDTO();
        query.setType(PlanTypeConstants.MONTH);
        final PageResult<PlanVO> result = planService.pagePlans(query);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).getType()).isEqualTo(PlanTypeConstants.MONTH);
        assertThat(result.getList().get(0).getTitle()).isEqualTo("读两本书");
    }

    private PlanSaveRequest saveRequest(final String type, final String title) {
        final PlanSaveRequest request = new PlanSaveRequest();
        request.setType(type);
        request.setTitle(title);
        request.setDetail("坚持就是胜利");
        return request;
    }

    private Plan existingPlan() {
        final Plan plan = new Plan();
        plan.setId(10L);
        plan.setType(PlanTypeConstants.MONTH);
        plan.setTitle("读两本书");
        plan.setDetail("坚持就是胜利");
        plan.setCreatedAt(LocalDateTime.of(2027, 1, 2, 10, 0));
        return plan;
    }
}
