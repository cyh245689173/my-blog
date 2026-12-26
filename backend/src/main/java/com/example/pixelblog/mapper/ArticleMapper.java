package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.dto.response.ArchiveArticleVO;
import com.example.pixelblog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章表 Mapper（复杂查询见 resources/mapper/ArticleMapper.xml）
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    /**
     * 归档用精简列表：指定状态的文章（未删除），按发布时间倒序
     */
    List<ArchiveArticleVO> selectArchiveArticles(@Param("status") String status);

    /**
     * slug 唯一性检查：包含已逻辑删除的记录（数据库唯一索引对已删除行同样生效）
     */
    long countBySlugIncludingDeleted(@Param("slug") String slug, @Param("excludeId") Long excludeId);
}
