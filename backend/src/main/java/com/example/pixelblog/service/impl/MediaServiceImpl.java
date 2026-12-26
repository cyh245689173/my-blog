package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.PageQueryDTO;
import com.example.pixelblog.dto.response.MediaVO;
import com.example.pixelblog.dto.response.UploadVO;
import com.example.pixelblog.entity.Media;
import com.example.pixelblog.mapper.MediaMapper;
import com.example.pixelblog.service.FileStorageService;
import com.example.pixelblog.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 媒体文件服务实现
 */
@Service
@RequiredArgsConstructor
public class MediaServiceImpl extends ServiceImpl<MediaMapper, Media> implements MediaService {

    private static final int ORIGINAL_NAME_MAX_LENGTH = 255;

    private final FileStorageService fileStorageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadVO upload(final MultipartFile file) {
        final FileStorageService.StoredFile stored = fileStorageService.store(file);
        final String originalName = truncate(file.getOriginalFilename(), ORIGINAL_NAME_MAX_LENGTH);

        final Media media = new Media();
        media.setOriginalName(originalName);
        media.setFileName(stored.fileName());
        media.setUrl(stored.url());
        media.setSize(file.getSize());
        media.setMimeType(stored.mimeType());
        save(media);

        return UploadVO.builder()
                .id(media.getId())
                .url(stored.url())
                .fileName(stored.fileName())
                .originalName(originalName)
                .size(file.getSize())
                .mimeType(stored.mimeType())
                .build();
    }

    @Override
    public PageResult<MediaVO> pageMedia(final PageQueryDTO query) {
        final Page<Media> result = page(new Page<>(query.pageOrDefault(), query.sizeOrDefault()),
                new LambdaQueryWrapper<Media>()
                        .orderByDesc(Media::getCreatedAt)
                        .orderByDesc(Media::getId));
        return PageResult.of(result, media -> MediaVO.builder()
                .id(media.getId())
                .url(media.getUrl())
                .fileName(media.getFileName())
                .originalName(media.getOriginalName())
                .size(media.getSize())
                .mimeType(media.getMimeType())
                .createdAt(media.getCreatedAt())
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMedia(final Long id) {
        final Media media = getById(id);
        if (media == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }
        // 先删磁盘文件（不存在则忽略），再删记录
        fileStorageService.delete(media.getUrl());
        removeById(id);
    }

    private String truncate(final String value, final int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
