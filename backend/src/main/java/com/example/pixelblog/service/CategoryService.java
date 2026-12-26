package com.example.pixelblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pixelblog.dto.request.CategorySaveRequest;
import com.example.pixelblog.dto.response.CategoryVO;
import com.example.pixelblog.entity.Category;

import java.util.List;

/**
 * 分类服务
 */
public interface CategoryService extends IService<Category> {

    /**
     * 分类列表（含每个分类下已发布文章数）
     */
    List<CategoryVO> listWithArticleCount();

    CategoryVO createCategory(CategorySaveRequest request);

    CategoryVO updateCategory(Long id, CategorySaveRequest request);

    /**
     * 删除分类：分类下仍有文章（含草稿）时拒绝删除
     */
    void deleteCategory(Long id);
}
