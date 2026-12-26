package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pixelblog.common.constant.ArticleStatusConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.TagSaveRequest;
import com.example.pixelblog.dto.response.TagVO;
import com.example.pixelblog.entity.ArticleTag;
import com.example.pixelblog.entity.Tag;
import com.example.pixelblog.mapper.ArticleTagMapper;
import com.example.pixelblog.mapper.TagMapper;
import com.example.pixelblog.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 标签服务实现
 */
@Service
@RequiredArgsConstructor
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private static final String TAG_NAME_EXISTS = "标签名已存在";
    private static final String TAG_SLUG_EXISTS = "标签 slug 已存在";
    private static final String TAG_NOT_FOUND = "标签不存在";

    private final ArticleTagMapper articleTagMapper;

    @Override
    public List<TagVO> listWithArticleCount() {
        return baseMapper.selectWithArticleCount(ArticleStatusConstants.PUBLISHED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TagVO createTag(final TagSaveRequest request) {
        final String name = request.getName().trim();
        final String slug = request.getSlug().trim();
        checkUnique(name, slug, null);

        final Tag tag = new Tag();
        tag.setName(name);
        tag.setSlug(slug);
        save(tag);
        return toVO(tag, 0L);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TagVO updateTag(final Long id, final TagSaveRequest request) {
        final Tag tag = getById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, TAG_NOT_FOUND);
        }
        final String name = request.getName().trim();
        final String slug = request.getSlug().trim();
        checkUnique(name, slug, id);

        tag.setName(name);
        tag.setSlug(slug);
        updateById(tag);

        final long publishedCount = listWithArticleCount().stream()
                .filter(vo -> Objects.equals(vo.getId(), id))
                .findFirst()
                .map(TagVO::getArticleCount)
                .orElse(0L);
        return toVO(tag, publishedCount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(final Long id) {
        final Tag tag = getById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, TAG_NOT_FOUND);
        }
        // 先清理文章-标签关联，再删除标签本身
        articleTagMapper.delete(new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getTagId, id));
        removeById(id);
    }

    private void checkUnique(final String name, final String slug, final Long excludeId) {
        final Long nameCount = baseMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, name)
                .ne(excludeId != null, Tag::getId, excludeId));
        if (nameCount != null && nameCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, TAG_NAME_EXISTS);
        }
        final Long slugCount = baseMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getSlug, slug)
                .ne(excludeId != null, Tag::getId, excludeId));
        if (slugCount != null && slugCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, TAG_SLUG_EXISTS);
        }
    }

    private TagVO toVO(final Tag tag, final Long articleCount) {
        return TagVO.builder()
                .id(tag.getId())
                .name(tag.getName())
                .slug(tag.getSlug())
                .articleCount(articleCount)
                .build();
    }
}
