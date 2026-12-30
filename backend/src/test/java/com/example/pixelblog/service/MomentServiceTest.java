package com.example.pixelblog.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.MomentQueryDTO;
import com.example.pixelblog.dto.request.MomentSaveRequest;
import com.example.pixelblog.dto.response.MomentVO;
import com.example.pixelblog.entity.Moment;
import com.example.pixelblog.entity.User;
import com.example.pixelblog.mapper.MomentMapper;
import com.example.pixelblog.mapper.UserMapper;
import com.example.pixelblog.service.impl.MomentServiceImpl;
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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MomentServiceTest {

    @Mock
    private MomentMapper momentMapper;

    @Mock
    private UserMapper userMapper;

    private MomentServiceImpl momentService;

    @BeforeEach
    void setUp() {
        momentService = new MomentServiceImpl(userMapper);
        ReflectionTestUtils.setField(momentService, "baseMapper", momentMapper);
        // 作者昵称查询的默认桩（部分用例不触发，用 lenient 避免 UnnecessaryStubbing）
        lenient().when(userMapper.selectOne(any())).thenReturn(ownerUser());
    }

    @Test
    void createMoment_whenTextOnly_shouldInsertAndReturnVO() {
        when(momentMapper.insert(any(Moment.class))).thenAnswer(invocation -> {
            final Moment moment = invocation.getArgument(0);
            moment.setId(10L);
            return 1;
        });

        final MomentVO vo = momentService.createMoment(textOnlyRequest());

        assertThat(vo.getId()).isEqualTo(10L);
        assertThat(vo.getContent()).isEqualTo("今天天气不错");
        assertThat(vo.getImages()).isNull();
        assertThat(vo.getLocation()).isEqualTo("杭州");
    }

    @Test
    void createMoment_whenImagesOnly_shouldKeepContentNull() {
        when(momentMapper.insert(any(Moment.class))).thenAnswer(invocation -> {
            final Moment moment = invocation.getArgument(0);
            moment.setId(11L);
            return 1;
        });

        final MomentVO vo = momentService.createMoment(imagesOnlyRequest());

        assertThat(vo.getId()).isEqualTo(11L);
        assertThat(vo.getContent()).isNull();
        assertThat(vo.getImages()).containsExactly("/uploads/2026/12/a.png", "/uploads/2026/12/b.png");
    }

    @Test
    void createMoment_whenImagesContainBlankAndDuplicates_shouldNormalize() {
        when(momentMapper.insert(any(Moment.class))).thenAnswer(invocation -> {
            final Moment moment = invocation.getArgument(0);
            moment.setId(12L);
            return 1;
        });
        final MomentSaveRequest request = imagesOnlyRequest();
        request.setImages(List.of(" /uploads/2026/12/a.png ", "  ", "/uploads/2026/12/a.png"));

        final MomentVO vo = momentService.createMoment(request);

        assertThat(vo.getImages()).containsExactly("/uploads/2026/12/a.png");
    }

    @Test
    void updateMoment_whenNotExists_shouldThrowNotFound() {
        when(momentMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> momentService.updateMoment(99L, textOnlyRequest()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(momentMapper, never()).updateById(any(Moment.class));
    }

    @Test
    void updateMoment_whenExists_shouldUpdateFieldsAndClearBlankOnes() {
        final Moment existing = existingMoment();
        when(momentMapper.selectById(10L)).thenReturn(existing);
        when(momentMapper.updateById(any(Moment.class))).thenReturn(1);
        final MomentSaveRequest request = textOnlyRequest();
        request.setContent("改一改");
        request.setLocation("   ");

        final MomentVO vo = momentService.updateMoment(10L, request);

        assertThat(vo.getContent()).isEqualTo("改一改");
        assertThat(vo.getLocation()).isNull();
        verify(momentMapper).updateById(existing);
    }

    @Test
    void deleteMoment_whenNotExists_shouldThrowNotFound() {
        when(momentMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> momentService.deleteMoment(99L))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(momentMapper, never()).deleteById(any(Serializable.class));
    }

    @Test
    void deleteMoment_whenExists_shouldRemoveById() {
        when(momentMapper.selectById(10L)).thenReturn(existingMoment());

        momentService.deleteMoment(10L);

        verify(momentMapper).deleteById(10L);
    }

    @Test
    @SuppressWarnings("unchecked")
    void pageMoments_shouldMapPageToVOs() {
        final Page<Moment> mockPage = new Page<>(1, 10);
        mockPage.setRecords(List.of(existingMoment()));
        mockPage.setTotal(1);
        when(momentMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(mockPage);

        final PageResult<MomentVO> result = momentService.pageMoments(new MomentQueryDTO());

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).getContent()).isEqualTo("今天天气不错");
        assertThat(result.getList().get(0).getImages()).containsExactly("/uploads/2026/12/sunset.png");
        assertThat(result.getList().get(0).getAuthor()).isEqualTo("站长");
    }

    private User ownerUser() {
        final User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setNickname("站长");
        user.setRole("ADMIN");
        return user;
    }

    private MomentSaveRequest textOnlyRequest() {
        final MomentSaveRequest request = new MomentSaveRequest();
        request.setContent("今天天气不错");
        request.setLocation("杭州");
        return request;
    }

    private MomentSaveRequest imagesOnlyRequest() {
        final MomentSaveRequest request = new MomentSaveRequest();
        request.setImages(List.of("/uploads/2026/12/a.png", "/uploads/2026/12/b.png"));
        return request;
    }

    private Moment existingMoment() {
        final Moment moment = new Moment();
        moment.setId(10L);
        moment.setContent("今天天气不错");
        moment.setLocation("杭州");
        moment.setImages(List.of("/uploads/2026/12/sunset.png"));
        moment.setCreatedAt(LocalDateTime.of(2026, 12, 26, 10, 0));
        return moment;
    }
}
