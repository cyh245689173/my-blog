package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.dto.response.TagVO;
import com.example.pixelblog.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 标签表 Mapper
 */
@Mapper
public interface TagMapper extends BaseMapper<Tag> {

    /**
     * 标签列表（含每个标签下已发布文章数），按文章数倒序
     */
    List<TagVO> selectWithArticleCount(@Param("publishedStatus") String publishedStatus);
}
