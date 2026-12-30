package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pixelblog.common.constant.RoleConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.MomentSaveRequest;
import com.example.pixelblog.dto.request.PageQueryDTO;
import com.example.pixelblog.dto.response.MomentVO;
import com.example.pixelblog.entity.Moment;
import com.example.pixelblog.entity.User;
import com.example.pixelblog.mapper.MomentMapper;
import com.example.pixelblog.mapper.UserMapper;
import com.example.pixelblog.service.MomentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 朋友圈动态服务实现
 */
@Service
@RequiredArgsConstructor
public class MomentServiceImpl extends ServiceImpl<MomentMapper, Moment> implements MomentService {

    private static final String MOMENT_NOT_FOUND = "动态不存在";

    private final UserMapper userMapper;

    @Override
    public PageResult<MomentVO> pageMoments(final PageQueryDTO query) {
        final Page<Moment> page = new Page<>(query.pageOrDefault(), query.sizeOrDefault());
        final Page<Moment> result = page(page, new LambdaQueryWrapper<Moment>()
                .orderByDesc(Moment::getCreatedAt)
                .orderByDesc(Moment::getId));
        final String author = fetchOwnerName();
        return PageResult.of(result, moment -> toVO(moment, author));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MomentVO createMoment(final MomentSaveRequest request) {
        final Moment moment = new Moment();
        applyRequest(moment, request);
        save(moment);
        return toVO(moment, fetchOwnerName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MomentVO updateMoment(final Long id, final MomentSaveRequest request) {
        final Moment moment = getById(id);
        if (moment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, MOMENT_NOT_FOUND);
        }
        applyRequest(moment, request);
        updateById(moment);
        return toVO(moment, fetchOwnerName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMoment(final Long id) {
        final Moment moment = getById(id);
        if (moment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, MOMENT_NOT_FOUND);
        }
        removeById(id);
    }

    private void applyRequest(final Moment moment, final MomentSaveRequest request) {
        moment.setContent(normalizeBlank(request.getContent()));
        moment.setLocation(normalizeBlank(request.getLocation()));
        moment.setImages(normalizeImages(request.getImages()));
    }

    private String normalizeBlank(final String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    /** 图片列表：逐项 trim 并去空、去重，空列表归一为 null */
    private List<String> normalizeImages(final List<String> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        final List<String> cleaned = images.stream()
                .map(String::trim)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
        return cleaned.isEmpty() ? null : cleaned;
    }

    private MomentVO toVO(final Moment moment, final String author) {
        return MomentVO.builder()
                .id(moment.getId())
                .author(author)
                .content(moment.getContent())
                .location(moment.getLocation())
                .images(moment.getImages())
                .createdAt(moment.getCreatedAt())
                .build();
    }

    /** 博主昵称：取最早的管理员用户，昵称未设置时回退登录名；无用户返回 null */
    private String fetchOwnerName() {
        final User owner = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getRole, RoleConstants.ADMIN)
                .orderByAsc(User::getId)
                .last("LIMIT 1"));
        if (owner == null) {
            return null;
        }
        return StringUtils.hasText(owner.getNickname()) ? owner.getNickname() : owner.getUsername();
    }
}
