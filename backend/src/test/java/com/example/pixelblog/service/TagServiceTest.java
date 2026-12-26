package com.example.pixelblog.service;

import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.TagSaveRequest;
import com.example.pixelblog.entity.Tag;
import com.example.pixelblog.mapper.ArticleTagMapper;
import com.example.pixelblog.mapper.TagMapper;
import com.example.pixelblog.service.impl.TagServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TagServiceTest {

    @Mock
    private TagMapper tagMapper;

    @Mock
    private ArticleTagMapper articleTagMapper;

    private TagServiceImpl tagService;

    @BeforeEach
    void setUp() {
        tagService = new TagServiceImpl(articleTagMapper);
        ReflectionTestUtils.setField(tagService, "baseMapper", tagMapper);
    }

    @Test
    void createTag_whenSlugExists_shouldThrowConflict() {
        when(tagMapper.selectCount(any())).thenReturn(0L, 1L);

        final TagSaveRequest request = new TagSaveRequest();
        request.setName("Java");
        request.setSlug("java");

        assertThatThrownBy(() -> tagService.createTag(request))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.CONFLICT.getCode());
                    assertThat(e.getMessage()).isEqualTo("标签 slug 已存在");
                });
        verify(tagMapper, never()).insert(any(Tag.class));
    }

    @Test
    void deleteTag_whenExists_shouldRemoveRelationsAndTag() {
        final Tag tag = new Tag();
        tag.setId(10L);
        tag.setName("Java");
        tag.setSlug("java");
        when(tagMapper.selectById(10L)).thenReturn(tag);

        tagService.deleteTag(10L);

        verify(articleTagMapper).delete(any());
        verify(tagMapper).deleteById(10L);
    }

    @Test
    void deleteTag_whenNotExists_shouldThrowNotFound() {
        when(tagMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> tagService.deleteTag(99L))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(tagMapper, never()).deleteById(any(java.io.Serializable.class));
    }
}
