package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.entity.ArticleTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文章-标签关联表 Mapper
 */
@Mapper
public interface ArticleTagMapper extends BaseMapper<ArticleTag> {
}
