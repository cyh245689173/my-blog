package com.example.pixelblog.service;

import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.PhotoSaveRequest;
import com.example.pixelblog.dto.response.PhotoVO;
import com.example.pixelblog.entity.Photo;
import com.example.pixelblog.mapper.PhotoMapper;
import com.example.pixelblog.service.impl.PhotoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoServiceTest {

    @Mock
    private PhotoMapper photoMapper;

    private PhotoServiceImpl photoService;

    @BeforeEach
    void setUp() {
        photoService = new PhotoServiceImpl();
        ReflectionTestUtils.setField(photoService, "baseMapper", photoMapper);
    }

    @Test
    void createPhoto_whenValid_shouldInsertAndReturnVO() {
        when(photoMapper.insert(any(Photo.class))).thenAnswer(invocation -> {
            final Photo photo = invocation.getArgument(0);
            photo.setId(10L);
            return 1;
        });

        final PhotoVO vo = photoService.createPhoto(saveRequest());

        assertThat(vo.getId()).isEqualTo(10L);
        assertThat(vo.getTitle()).isEqualTo("西湖日落");
        assertThat(vo.getUrl()).isEqualTo("/uploads/2026/12/sunset.png");
        assertThat(vo.getLocation()).isEqualTo("杭州");
        assertThat(vo.getShotAt()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(vo.getSort()).isEqualTo(1);
    }

    @Test
    void updatePhoto_whenNotExists_shouldThrowNotFound() {
        when(photoMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> photoService.updatePhoto(99L, saveRequest()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(photoMapper, never()).updateById(any(Photo.class));
    }

    @Test
    void updatePhoto_whenExists_shouldUpdateFieldsAndClearBlankOnes() {
        final Photo existing = existingPhoto();
        when(photoMapper.selectById(10L)).thenReturn(existing);
        when(photoMapper.updateById(any(Photo.class))).thenReturn(1);
        final PhotoSaveRequest request = saveRequest();
        request.setTitle("新标题");
        request.setLocation("   ");
        request.setShotAt(null);

        final PhotoVO vo = photoService.updatePhoto(10L, request);

        assertThat(vo.getTitle()).isEqualTo("新标题");
        assertThat(vo.getLocation()).isNull();
        assertThat(vo.getShotAt()).isNull();
        verify(photoMapper).updateById(existing);
    }

    @Test
    void deletePhoto_whenNotExists_shouldThrowNotFound() {
        when(photoMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> photoService.deletePhoto(99L))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(photoMapper, never()).deleteById(any(Serializable.class));
    }

    @Test
    void deletePhoto_whenExists_shouldRemoveById() {
        when(photoMapper.selectById(10L)).thenReturn(existingPhoto());

        photoService.deletePhoto(10L);

        verify(photoMapper).deleteById(10L);
    }

    @Test
    void listPhotos_shouldMapEntitiesToVOs() {
        when(photoMapper.selectList(any())).thenReturn(List.of(existingPhoto()));

        final List<PhotoVO> result = photoService.listPhotos();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("西湖日落");
        assertThat(result.get(0).getUrl()).isEqualTo("/uploads/2026/12/sunset.png");
    }

    private PhotoSaveRequest saveRequest() {
        final PhotoSaveRequest request = new PhotoSaveRequest();
        request.setTitle("西湖日落");
        request.setUrl("/uploads/2026/12/sunset.png");
        request.setLocation("杭州");
        request.setShotAt(LocalDate.of(2026, 12, 1));
        request.setSort(1);
        return request;
    }

    private Photo existingPhoto() {
        final Photo photo = new Photo();
        photo.setId(10L);
        photo.setTitle("西湖日落");
        photo.setUrl("/uploads/2026/12/sunset.png");
        photo.setLocation("杭州");
        photo.setShotAt(LocalDate.of(2026, 12, 1));
        photo.setSort(1);
        photo.setCreatedAt(LocalDateTime.of(2026, 12, 26, 10, 0));
        return photo;
    }
}
