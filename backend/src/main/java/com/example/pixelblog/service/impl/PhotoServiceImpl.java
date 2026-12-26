package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.PhotoSaveRequest;
import com.example.pixelblog.dto.response.PhotoVO;
import com.example.pixelblog.entity.Photo;
import com.example.pixelblog.mapper.PhotoMapper;
import com.example.pixelblog.service.PhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 照片墙服务实现
 */
@Service
@RequiredArgsConstructor
public class PhotoServiceImpl extends ServiceImpl<PhotoMapper, Photo> implements PhotoService {

    private static final String PHOTO_NOT_FOUND = "照片不存在";

    @Override
    public List<PhotoVO> listPhotos() {
        return list(new LambdaQueryWrapper<Photo>()
                .orderByAsc(Photo::getSort)
                .orderByDesc(Photo::getShotAt)
                .orderByDesc(Photo::getId))
                .stream().map(this::toVO).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoVO createPhoto(final PhotoSaveRequest request) {
        final Photo photo = new Photo();
        applyRequest(photo, request);
        save(photo);
        return toVO(photo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoVO updatePhoto(final Long id, final PhotoSaveRequest request) {
        final Photo photo = getById(id);
        if (photo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, PHOTO_NOT_FOUND);
        }
        applyRequest(photo, request);
        updateById(photo);
        return toVO(photo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePhoto(final Long id) {
        final Photo photo = getById(id);
        if (photo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, PHOTO_NOT_FOUND);
        }
        removeById(id);
    }

    private void applyRequest(final Photo photo, final PhotoSaveRequest request) {
        photo.setTitle(request.getTitle().trim());
        photo.setUrl(request.getUrl().trim());
        photo.setDescription(normalizeBlank(request.getDescription()));
        photo.setLocation(normalizeBlank(request.getLocation()));
        photo.setShotAt(request.getShotAt());
        photo.setSort(request.getSort() == null ? 0 : request.getSort());
    }

    private String normalizeBlank(final String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private PhotoVO toVO(final Photo photo) {
        return PhotoVO.builder()
                .id(photo.getId())
                .title(photo.getTitle())
                .description(photo.getDescription())
                .location(photo.getLocation())
                .shotAt(photo.getShotAt())
                .url(photo.getUrl())
                .sort(photo.getSort())
                .createdAt(photo.getCreatedAt())
                .build();
    }
}
