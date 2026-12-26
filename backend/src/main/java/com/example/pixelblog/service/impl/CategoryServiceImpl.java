package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pixelblog.common.constant.ArticleStatusConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.CategorySaveRequest;
import com.example.pixelblog.dto.response.CategoryVO;
import com.example.pixelblog.entity.Article;
import com.example.pixelblog.entity.Category;
import com.example.pixelblog.mapper.ArticleMapper;
import com.example.pixelblog.mapper.CategoryMapper;
import com.example.pixelblog.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类服务实现
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private static final String CATEGORY_NAME_EXISTS = "分类名已存在";
    private static final String CATEGORY_SLUG_EXISTS = "分类 slug 已存在";
    private static final String CATEGORY_NOT_FOUND = "分类不存在";

    private final ArticleMapper articleMapper;

    @Override
    public List<CategoryVO> listWithArticleCount() {
        return baseMapper.selectWithArticleCount(ArticleStatusConstants.PUBLISHED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryVO createCategory(final CategorySaveRequest request) {
        final String name = request.getName().trim();
        final String slug = request.getSlug().trim();
        checkUnique(name, slug, null);

        final Category category = new Category();
        category.setName(name);
        category.setSlug(slug);
        category.setDescription(normalizeBlank(request.getDescription()));
        category.setSort(request.getSort() == null ? 0 : request.getSort());
        save(category);
        return toVO(category, 0L);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryVO updateCategory(final Long id, final CategorySaveRequest request) {
        final Category category = getById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, CATEGORY_NOT_FOUND);
        }
        final String name = request.getName().trim();
        final String slug = request.getSlug().trim();
        checkUnique(name, slug, id);

        category.setName(name);
        category.setSlug(slug);
        category.setDescription(normalizeBlank(request.getDescription()));
        if (request.getSort() != null) {
            category.setSort(request.getSort());
        }
        updateById(category);

        return toVO(category, countPublishedArticles(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(final Long id) {
        final Category category = getById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, CATEGORY_NOT_FOUND);
        }
        // 逻辑删除由 MyBatis-Plus 自动追加 deleted = 0，这里统计的是未删除的文章（含草稿）
        final Long articleCount = articleMapper.selectCount(
                new LambdaQueryWrapper<Article>().eq(Article::getCategoryId, id));
        if (articleCount != null && articleCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "该分类下仍有 " + articleCount + " 篇文章，请先移动或删除文章");
        }
        removeById(id);
    }

    private void checkUnique(final String name, final String slug, final Long excludeId) {
        final Long nameCount = baseMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)
                .ne(excludeId != null, Category::getId, excludeId));
        if (nameCount != null && nameCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, CATEGORY_NAME_EXISTS);
        }
        final Long slugCount = baseMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getSlug, slug)
                .ne(excludeId != null, Category::getId, excludeId));
        if (slugCount != null && slugCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, CATEGORY_SLUG_EXISTS);
        }
    }

    private long countPublishedArticles(final Long categoryId) {
        final Long count = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getCategoryId, categoryId)
                .eq(Article::getStatus, ArticleStatusConstants.PUBLISHED));
        return count == null ? 0L : count;
    }

    private String normalizeBlank(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private CategoryVO toVO(final Category category, final Long articleCount) {
        return CategoryVO.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .sort(category.getSort())
                .articleCount(articleCount)
                .build();
    }
}
