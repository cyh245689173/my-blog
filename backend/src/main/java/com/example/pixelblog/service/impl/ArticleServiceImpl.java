package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pixelblog.common.constant.ArticleStatusConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.common.util.MarkdownRenderer;
import com.example.pixelblog.common.util.TextStats;
import com.example.pixelblog.dto.request.AdminArticleQueryDTO;
import com.example.pixelblog.dto.request.ArticleQueryDTO;
import com.example.pixelblog.dto.request.ArticleSaveRequest;
import com.example.pixelblog.dto.response.AdminArticleDetailVO;
import com.example.pixelblog.dto.response.AdminArticleListVO;
import com.example.pixelblog.dto.response.ArticleAdjacentVO;
import com.example.pixelblog.dto.response.ArchiveArticleVO;
import com.example.pixelblog.dto.response.ArchiveYearVO;
import com.example.pixelblog.dto.response.ArticleDetailVO;
import com.example.pixelblog.dto.response.ArticleListVO;
import com.example.pixelblog.dto.response.FeedArticleVO;
import com.example.pixelblog.dto.response.CategoryBriefVO;
import com.example.pixelblog.dto.response.TagBriefVO;
import com.example.pixelblog.entity.Article;
import com.example.pixelblog.entity.ArticleTag;
import com.example.pixelblog.entity.Category;
import com.example.pixelblog.entity.Tag;
import com.example.pixelblog.mapper.ArticleMapper;
import com.example.pixelblog.mapper.ArticleTagMapper;
import com.example.pixelblog.mapper.CategoryMapper;
import com.example.pixelblog.mapper.TagMapper;
import com.example.pixelblog.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 文章服务实现
 */
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    /** 自动摘要最大长度（超出截断并追加省略号） */
    private static final int SUMMARY_MAX_LENGTH = 160;

    private static final String ARTICLE_NOT_FOUND = "文章不存在";
    private static final String ARTICLE_NOT_PUBLISHED = "文章不存在或未发布";
    private static final String SLUG_EXISTS = "slug 已存在，请换一个";
    private static final String CATEGORY_NOT_FOUND = "所选分类不存在";
    private static final String TAG_NOT_FOUND = "存在无效的标签";

    private final ArticleTagMapper articleTagMapper;
    private final TagMapper tagMapper;
    private final CategoryMapper categoryMapper;
    private final MarkdownRenderer markdownRenderer;

    // ==================== 前台 ====================

    @Override
    public PageResult<ArticleListVO> pagePublished(final ArticleQueryDTO query) {
        final int pageNo = query.pageOrDefault();
        final int pageSize = query.sizeOrDefault();

        final LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, ArticleStatusConstants.PUBLISHED);

        if (StringUtils.hasText(query.getKeyword())) {
            final String keyword = query.getKeyword().trim();
            // 关键词匹配：标题 / 摘要 / 正文（Markdown 原文）
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or().like(Article::getSummary, keyword)
                    .or().like(Article::getContentMd, keyword));
        }
        if (StringUtils.hasText(query.getCategory())) {
            final Category category = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
                    .eq(Category::getSlug, query.getCategory().trim()));
            if (category == null) {
                return emptyPage(pageNo, pageSize);
            }
            wrapper.eq(Article::getCategoryId, category.getId());
        }
        if (StringUtils.hasText(query.getTag())) {
            final Tag tag = tagMapper.selectOne(new LambdaQueryWrapper<Tag>()
                    .eq(Tag::getSlug, query.getTag().trim()));
            if (tag == null) {
                return emptyPage(pageNo, pageSize);
            }
            final List<Long> articleIds = articleTagMapper.selectList(new LambdaQueryWrapper<ArticleTag>()
                            .select(ArticleTag::getArticleId)
                            .eq(ArticleTag::getTagId, tag.getId()))
                    .stream().map(ArticleTag::getArticleId).toList();
            if (articleIds.isEmpty()) {
                return emptyPage(pageNo, pageSize);
            }
            wrapper.in(Article::getId, articleIds);
        }

        // 置顶文章优先：MySQL 中 ORDER BY pinned_at DESC 时 NULL（未置顶）自动排在最后，
        // 置顶文章之间按置顶时间倒序，其余按发布时间倒序
        wrapper.orderByDesc(Article::getPinnedAt)
                .orderByDesc(Article::getPublishedAt)
                .orderByDesc(Article::getId);

        final Page<Article> result = page(new Page<>(pageNo, pageSize), wrapper);
        final List<ArticleListVO> records = toListVOs(result.getRecords());
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleDetailVO getPublishedBySlug(final String slug) {
        final Article article = getOne(new LambdaQueryWrapper<Article>()
                .eq(Article::getSlug, slug)
                .eq(Article::getStatus, ArticleStatusConstants.PUBLISHED));
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, ARTICLE_NOT_PUBLISHED);
        }

        // 浏览量数据库原子自增 +1
        update(new LambdaUpdateWrapper<Article>()
                .eq(Article::getId, article.getId())
                .setSql("view_count = view_count + 1"));
        article.setViewCount(article.getViewCount() == null ? 1 : article.getViewCount() + 1);

        final Category category = article.getCategoryId() == null
                ? null : categoryMapper.selectById(article.getCategoryId());
        return ArticleDetailVO.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .summary(article.getSummary())
                .cover(article.getCover())
                .contentHtml(article.getContentHtml())
                .category(toCategoryBrief(category))
                .tags(loadTagBriefs(article.getId()))
                .publishedAt(article.getPublishedAt())
                .viewCount(article.getViewCount())
                .prev(toAdjacent(findAdjacent(article, true)))
                .next(toAdjacent(findAdjacent(article, false)))
                .build();
    }

    /**
     * 查询相邻的已发布文章：previous=true 取更早发布的一篇（上一篇），否则取更晚发布的一篇（下一篇）
     * <p>同一发布时间按 id 排序打破平局</p>
     */
    private Article findAdjacent(final Article current, final boolean previous) {
        final LocalDateTime publishedAt = current.getPublishedAt();
        if (publishedAt == null) {
            return null;
        }
        final LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, ArticleStatusConstants.PUBLISHED);
        if (previous) {
            wrapper.and(w -> w.lt(Article::getPublishedAt, publishedAt)
                            .or(x -> x.eq(Article::getPublishedAt, publishedAt).lt(Article::getId, current.getId())))
                    .orderByDesc(Article::getPublishedAt)
                    .orderByDesc(Article::getId);
        } else {
            wrapper.and(w -> w.gt(Article::getPublishedAt, publishedAt)
                            .or(x -> x.eq(Article::getPublishedAt, publishedAt).gt(Article::getId, current.getId())))
                    .orderByAsc(Article::getPublishedAt)
                    .orderByAsc(Article::getId);
        }
        wrapper.last("LIMIT 1");
        return getOne(wrapper, false);
    }

    private ArticleAdjacentVO toAdjacent(final Article article) {
        if (article == null) {
            return null;
        }
        return ArticleAdjacentVO.builder()
                .slug(article.getSlug())
                .title(article.getTitle())
                .build();
    }

    @Override
    public List<ArchiveYearVO> listArchives() {
        final List<ArchiveArticleVO> flat = baseMapper.selectArchiveArticles(ArticleStatusConstants.PUBLISHED);
        // SQL 已按发布时间倒序，按年份聚合保持顺序
        final Map<Integer, List<ArchiveArticleVO>> byYear = new LinkedHashMap<>();
        for (final ArchiveArticleVO item : flat) {
            final int year = item.getPublishedAt() == null ? 0 : item.getPublishedAt().getYear();
            byYear.computeIfAbsent(year, key -> new ArrayList<>()).add(item);
        }
        return byYear.entrySet().stream()
                .map(entry -> ArchiveYearVO.builder()
                        .year(entry.getKey())
                        .count(entry.getValue().size())
                        .articles(entry.getValue())
                        .build())
                .toList();
    }

    // ==================== 内容分发 / 机器可读 ====================

    @Override
    public List<FeedArticleVO> listFeedArticles() {
        final List<Article> articles = list(new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, ArticleStatusConstants.PUBLISHED)
                .orderByDesc(Article::getPublishedAt)
                .orderByDesc(Article::getId));
        if (articles.isEmpty()) {
            return List.of();
        }
        final List<Long> articleIds = articles.stream().map(Article::getId).toList();
        final Set<Long> categoryIds = articles.stream().map(Article::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        final Map<Long, CategoryBriefVO> categoryMap = loadCategoryBriefs(categoryIds);
        final Map<Long, List<TagBriefVO>> tagsByArticle = loadTagsByArticle(articleIds);

        return articles.stream().map(article -> {
            final int wordCount = TextStats.countWords(markdownRenderer.toPlainText(article.getContentMd()));
            return FeedArticleVO.builder()
                    .id(article.getId())
                    .title(article.getTitle())
                    .slug(article.getSlug())
                    .summary(article.getSummary())
                    .cover(article.getCover())
                    .contentMd(article.getContentMd())
                    .contentHtml(article.getContentHtml())
                    .category(article.getCategoryId() == null ? null : categoryMap.get(article.getCategoryId()))
                    .tags(tagsByArticle.getOrDefault(article.getId(), List.of()))
                    .publishedAt(article.getPublishedAt())
                    .updatedAt(article.getUpdatedAt())
                    .viewCount(article.getViewCount())
                    .wordCount(wordCount)
                    .readingMinutes(TextStats.readingMinutes(wordCount))
                    .build();
        }).toList();
    }

    @Override
    public String getPublishedMarkdown(final String slug) {
        final Article article = getOne(new LambdaQueryWrapper<Article>()
                .eq(Article::getSlug, slug)
                .eq(Article::getStatus, ArticleStatusConstants.PUBLISHED), false);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, ARTICLE_NOT_PUBLISHED);
        }
        return article.getContentMd();
    }

    @Override
    public long countPublished() {
        return count(new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, ArticleStatusConstants.PUBLISHED));
    }

    // ==================== 后台 ====================

    @Override
    public PageResult<AdminArticleListVO> pageAdmin(final AdminArticleQueryDTO query) {
        final int pageNo = query.pageOrDefault();
        final int pageSize = query.sizeOrDefault();

        final LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(Article::getTitle, query.getKeyword().trim());
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(Article::getStatus, query.getStatus().trim());
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Article::getCategoryId, query.getCategoryId());
        }
        // 置顶文章优先（NULL 置顶时间自动排在最后），其余按创建时间倒序
        wrapper.orderByDesc(Article::getPinnedAt)
                .orderByDesc(Article::getCreatedAt)
                .orderByDesc(Article::getId);

        final Page<Article> result = page(new Page<>(pageNo, pageSize), wrapper);
        final List<AdminArticleListVO> records = toAdminListVOs(result.getRecords());
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pinArticle(final Long id) {
        final Article article = getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, ARTICLE_NOT_FOUND);
        }
        if (article.getPinnedAt() == null) {
            // 记录置顶时间；已置顶则忽略（不刷新置顶时间）。
            // 必须用 UpdateWrapper 精确更新：实体含多个 ALWAYS 策略字段
            // （summary/cover/categoryId/publishedAt），部分实体 updateById
            // 会把这些字段写成 NULL
            update(new LambdaUpdateWrapper<Article>()
                    .eq(Article::getId, id)
                    .set(Article::getPinnedAt, LocalDateTime.now()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unpinArticle(final Long id) {
        final Article article = getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, ARTICLE_NOT_FOUND);
        }
        if (article.getPinnedAt() != null) {
            update(new LambdaUpdateWrapper<Article>()
                    .eq(Article::getId, id)
                    .set(Article::getPinnedAt, null));
        }
    }

    @Override
    public AdminArticleDetailVO getAdminDetail(final Long id) {
        final Article article = getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, ARTICLE_NOT_FOUND);
        }
        return AdminArticleDetailVO.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .summary(article.getSummary())
                .contentMd(article.getContentMd())
                .cover(article.getCover())
                .categoryId(article.getCategoryId())
                .tagIds(loadTagIds(id))
                .status(article.getStatus())
                .publishedAt(article.getPublishedAt())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminArticleDetailVO createArticle(final ArticleSaveRequest request) {
        final String slug = request.getSlug().trim();
        validateSlugUnique(slug, null);
        validateCategoryExists(request.getCategoryId());
        final List<Long> tagIds = validateAndNormalizeTagIds(request.getTagIds());

        final Article article = new Article();
        applyCommonFields(article, request);
        article.setSlug(slug);
        article.setPublishedAt(resolvePublishedAt(request.getStatus(), request.getPublishedAt(), null));
        article.setViewCount(0);
        save(article);

        replaceArticleTags(article.getId(), tagIds);
        return getAdminDetail(article.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminArticleDetailVO updateArticle(final Long id, final ArticleSaveRequest request) {
        final Article article = getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, ARTICLE_NOT_FOUND);
        }
        final String slug = request.getSlug().trim();
        validateSlugUnique(slug, id);
        validateCategoryExists(request.getCategoryId());
        final List<Long> tagIds = validateAndNormalizeTagIds(request.getTagIds());

        applyCommonFields(article, request);
        article.setSlug(slug);
        article.setPublishedAt(resolvePublishedAt(request.getStatus(), request.getPublishedAt(), article.getPublishedAt()));
        updateById(article);

        replaceArticleTags(id, tagIds);
        return getAdminDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(final Long id) {
        final Article article = getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, ARTICLE_NOT_FOUND);
        }
        removeById(id);
    }

    // ==================== 私有方法 ====================

    /**
     * 将请求中的可编辑字段写入实体（标题、正文渲染清洗、摘要、封面、分类、状态）
     */
    private void applyCommonFields(final Article article, final ArticleSaveRequest request) {
        article.setTitle(request.getTitle().trim());
        article.setContentMd(request.getContentMd());
        article.setContentHtml(markdownRenderer.renderToSafeHtml(request.getContentMd()));
        article.setSummary(resolveSummary(request.getSummary(), request.getContentMd()));
        article.setCover(normalizeBlank(request.getCover()));
        article.setCategoryId(request.getCategoryId());
        article.setStatus(request.getStatus());
    }

    /**
     * 摘要：显式填写则使用；否则由正文渲染后的纯文本截取前 160 字
     */
    private String resolveSummary(final String requestedSummary, final String contentMd) {
        if (StringUtils.hasText(requestedSummary)) {
            return requestedSummary.trim();
        }
        final String plainText = markdownRenderer.toPlainText(contentMd);
        if (plainText.length() <= SUMMARY_MAX_LENGTH) {
            return plainText;
        }
        return plainText.substring(0, SUMMARY_MAX_LENGTH) + "…";
    }

    /**
     * 发布时间：显式传入优先；发布状态且为空时取原值，原值也没有则取当前时间
     */
    private LocalDateTime resolvePublishedAt(final String status,
                                             final LocalDateTime requested,
                                             final LocalDateTime existing) {
        if (requested != null) {
            return requested;
        }
        if (ArticleStatusConstants.PUBLISHED.equals(status)) {
            return existing != null ? existing : LocalDateTime.now();
        }
        return existing;
    }

    private void validateSlugUnique(final String slug, final Long excludeId) {
        if (baseMapper.countBySlugIncludingDeleted(slug, excludeId) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, SLUG_EXISTS);
        }
    }

    private void validateCategoryExists(final Long categoryId) {
        if (categoryId != null && categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, CATEGORY_NOT_FOUND);
        }
    }

    /**
     * 标签校验：全部存在才通过，返回去重后的标签 ID 列表
     */
    private List<Long> validateAndNormalizeTagIds(final List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return List.of();
        }
        final List<Long> distinctTagIds = tagIds.stream().filter(Objects::nonNull).distinct().toList();
        if (distinctTagIds.isEmpty()) {
            return List.of();
        }
        final List<Tag> existing = tagMapper.selectBatchIds(distinctTagIds);
        if (existing.size() != distinctTagIds.size()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, TAG_NOT_FOUND);
        }
        return distinctTagIds;
    }

    /**
     * 覆盖式重建文章-标签关联（先删后插）
     */
    private void replaceArticleTags(final Long articleId, final List<Long> tagIds) {
        articleTagMapper.delete(new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, articleId));
        for (final Long tagId : tagIds) {
            final ArticleTag relation = new ArticleTag();
            relation.setArticleId(articleId);
            relation.setTagId(tagId);
            articleTagMapper.insert(relation);
        }
    }

    private String normalizeBlank(final String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private PageResult<ArticleListVO> emptyPage(final int pageNo, final int pageSize) {
        return new PageResult<>(List.of(), 0L, pageNo, pageSize);
    }

    private List<Long> loadTagIds(final Long articleId) {
        return articleTagMapper.selectList(new LambdaQueryWrapper<ArticleTag>()
                        .eq(ArticleTag::getArticleId, articleId))
                .stream().map(ArticleTag::getTagId).toList();
    }

    private List<TagBriefVO> loadTagBriefs(final Long articleId) {
        final List<Long> tagIds = loadTagIds(articleId);
        if (tagIds.isEmpty()) {
            return List.of();
        }
        final Map<Long, Tag> tagMap = tagMapper.selectBatchIds(tagIds).stream()
                .collect(Collectors.toMap(Tag::getId, Function.identity()));
        return tagIds.stream().map(tagMap::get).filter(Objects::nonNull)
                .map(this::toTagBrief).toList();
    }

    private Map<Long, List<TagBriefVO>> loadTagsByArticle(final List<Long> articleIds) {
        if (articleIds.isEmpty()) {
            return Map.of();
        }
        final List<ArticleTag> relations = articleTagMapper.selectList(
                new LambdaQueryWrapper<ArticleTag>().in(ArticleTag::getArticleId, articleIds));
        if (relations.isEmpty()) {
            return Map.of();
        }
        final List<Long> tagIds = relations.stream().map(ArticleTag::getTagId).distinct().toList();
        final Map<Long, Tag> tagMap = tagMapper.selectBatchIds(tagIds).stream()
                .collect(Collectors.toMap(Tag::getId, Function.identity()));
        final Map<Long, List<TagBriefVO>> result = new HashMap<>();
        for (final ArticleTag relation : relations) {
            final Tag tag = tagMap.get(relation.getTagId());
            if (tag != null) {
                result.computeIfAbsent(relation.getArticleId(), key -> new ArrayList<>())
                        .add(toTagBrief(tag));
            }
        }
        return result;
    }

    private Map<Long, CategoryBriefVO> loadCategoryBriefs(final Collection<Long> categoryIds) {
        if (categoryIds.isEmpty()) {
            return Map.of();
        }
        return categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, this::toCategoryBrief));
    }

    private CategoryBriefVO toCategoryBrief(final Category category) {
        if (category == null) {
            return null;
        }
        return CategoryBriefVO.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .build();
    }

    private TagBriefVO toTagBrief(final Tag tag) {
        return TagBriefVO.builder()
                .id(tag.getId())
                .name(tag.getName())
                .slug(tag.getSlug())
                .build();
    }

    /**
     * 批量组装前台列表 VO（分类、标签均为批量查询，避免 N+1）
     */
    private List<ArticleListVO> toListVOs(final List<Article> articles) {
        if (articles.isEmpty()) {
            return List.of();
        }
        final List<Long> articleIds = articles.stream().map(Article::getId).toList();
        final Set<Long> categoryIds = articles.stream().map(Article::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        final Map<Long, CategoryBriefVO> categoryMap = loadCategoryBriefs(categoryIds);
        final Map<Long, List<TagBriefVO>> tagsByArticle = loadTagsByArticle(articleIds);

        return articles.stream()
                .map(article -> ArticleListVO.builder()
                        .id(article.getId())
                        .title(article.getTitle())
                        .slug(article.getSlug())
                        .summary(article.getSummary())
                        .cover(article.getCover())
                        .category(article.getCategoryId() == null ? null : categoryMap.get(article.getCategoryId()))
                        .tags(tagsByArticle.getOrDefault(article.getId(), List.of()))
                        .publishedAt(article.getPublishedAt())
                        .pinned(article.getPinnedAt() != null)
                        .viewCount(article.getViewCount())
                        .build())
                .toList();
    }

    /**
     * 批量组装后台列表 VO
     */
    private List<AdminArticleListVO> toAdminListVOs(final List<Article> articles) {
        if (articles.isEmpty()) {
            return List.of();
        }
        final List<Long> articleIds = articles.stream().map(Article::getId).toList();
        final Set<Long> categoryIds = articles.stream().map(Article::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        final Map<Long, CategoryBriefVO> categoryMap = loadCategoryBriefs(categoryIds);
        final Map<Long, List<TagBriefVO>> tagsByArticle = loadTagsByArticle(articleIds);

        return articles.stream()
                .map(article -> AdminArticleListVO.builder()
                        .id(article.getId())
                        .title(article.getTitle())
                        .slug(article.getSlug())
                        .status(article.getStatus())
                        .cover(article.getCover())
                        .category(article.getCategoryId() == null ? null : categoryMap.get(article.getCategoryId()))
                        .tags(tagsByArticle.getOrDefault(article.getId(), List.of()))
                        .publishedAt(article.getPublishedAt())
                        .pinned(article.getPinnedAt() != null)
                        .viewCount(article.getViewCount())
                        .createdAt(article.getCreatedAt())
                        .updatedAt(article.getUpdatedAt())
                        .build())
                .toList();
    }
}
