package com.example.pixelblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pixelblog.dto.request.TagSaveRequest;
import com.example.pixelblog.dto.response.TagVO;
import com.example.pixelblog.entity.Tag;

import java.util.List;

/**
 * 标签服务
 */
public interface TagService extends IService<Tag> {

    /**
     * 标签列表（含每个标签下已发布文章数）
     */
    List<TagVO> listWithArticleCount();

    TagVO createTag(TagSaveRequest request);

    TagVO updateTag(Long id, TagSaveRequest request);

    /**
     * 删除标签：同时清理文章-标签关联
     */
    void deleteTag(Long id);
}
