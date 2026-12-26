package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.dto.response.CategoryVO;
import com.example.pixelblog.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类表 Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 分类列表（含每个分类下已发布文章数），按 sort 升序
     */
    List<CategoryVO> selectWithArticleCount(@Param("publishedStatus") String publishedStatus);
}
