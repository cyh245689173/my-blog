package com.example.pixelblog.service;

import com.example.pixelblog.common.constant.ArticleStatusConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.CategorySaveRequest;
import com.example.pixelblog.dto.response.CategoryVO;
import com.example.pixelblog.entity.Category;
import com.example.pixelblog.mapper.ArticleMapper;
import com.example.pixelblog.mapper.CategoryMapper;
import com.example.pixelblog.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.Serializable;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ArticleMapper articleMapper;

    private CategoryServiceImpl categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryServiceImpl(articleMapper);
        ReflectionTestUtils.setField(categoryService, "baseMapper", categoryMapper);
    }

    @Test
    void createCategory_whenNameExists_shouldThrowConflict() {
        when(categoryMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> categoryService.createCategory(saveRequest("技术", "tech")))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.CONFLICT.getCode());
                    assertThat(e.getMessage()).isEqualTo("分类名已存在");
                });
        verify(categoryMapper, never()).insert(any(Category.class));
    }

    @Test
    void createCategory_whenSlugExists_shouldThrowConflict() {
        // 第一次查询（名称）通过，第二次查询（slug）冲突
        when(categoryMapper.selectCount(any())).thenReturn(0L, 1L);

        assertThatThrownBy(() -> categoryService.createCategory(saveRequest("技术", "tech")))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.CONFLICT.getCode());
                    assertThat(e.getMessage()).isEqualTo("分类 slug 已存在");
                });
        verify(categoryMapper, never()).insert(any(Category.class));
    }

    @Test
    void createCategory_whenValid_shouldInsertAndReturnVO() {
        when(categoryMapper.selectCount(any())).thenReturn(0L);
        when(categoryMapper.insert(any(Category.class))).thenAnswer(invocation -> {
            final Category category = invocation.getArgument(0);
            category.setId(10L);
            return 1;
        });

        final CategoryVO vo = categoryService.createCategory(saveRequest("技术", "tech"));

        assertThat(vo.getId()).isEqualTo(10L);
        assertThat(vo.getName()).isEqualTo("技术");
        assertThat(vo.getSlug()).isEqualTo("tech");
        assertThat(vo.getSort()).isZero();
        assertThat(vo.getArticleCount()).isZero();
    }

    @Test
    void updateCategory_whenNotExists_shouldThrowNotFound() {
        when(categoryMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> categoryService.updateCategory(99L, saveRequest("技术", "tech")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
    }

    @Test
    void deleteCategory_whenHasArticles_shouldThrowConflict() {
        when(categoryMapper.selectById(10L)).thenReturn(existingCategory());
        when(articleMapper.selectCount(any())).thenReturn(2L);

        assertThatThrownBy(() -> categoryService.deleteCategory(10L))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.CONFLICT.getCode());
                    assertThat(e.getMessage()).contains("2 篇文章");
                });
        verify(categoryMapper, never()).deleteById(any(Serializable.class));
    }

    @Test
    void deleteCategory_whenExistsAndNoArticles_shouldDelete() {
        when(categoryMapper.selectById(10L)).thenReturn(existingCategory());
        when(articleMapper.selectCount(any())).thenReturn(0L);

        categoryService.deleteCategory(10L);

        verify(categoryMapper).deleteById(10L);
    }

    @Test
    void listWithArticleCount_shouldDelegateToMapper() {
        when(categoryMapper.selectWithArticleCount(ArticleStatusConstants.PUBLISHED))
                .thenReturn(List.of(CategoryVO.builder().name("技术").articleCount(3L).build()));

        final List<CategoryVO> result = categoryService.listWithArticleCount();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getArticleCount()).isEqualTo(3L);
    }

    private CategorySaveRequest saveRequest(final String name, final String slug) {
        final CategorySaveRequest request = new CategorySaveRequest();
        request.setName(name);
        request.setSlug(slug);
        return request;
    }

    private Category existingCategory() {
        final Category category = new Category();
        category.setId(10L);
        category.setName("技术");
        category.setSlug("tech");
        category.setSort(1);
        return category;
    }
}
