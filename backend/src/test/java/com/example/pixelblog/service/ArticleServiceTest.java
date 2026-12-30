package com.example.pixelblog.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.pixelblog.common.constant.ArticleStatusConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.common.util.MarkdownRenderer;
import com.example.pixelblog.dto.request.ArticleQueryDTO;
import com.example.pixelblog.dto.request.ArticleSaveRequest;
import com.example.pixelblog.dto.response.AdminArticleDetailVO;
import com.example.pixelblog.dto.response.ArchiveArticleVO;
import com.example.pixelblog.dto.response.ArchiveYearVO;
import com.example.pixelblog.dto.response.ArticleDetailVO;
import com.example.pixelblog.dto.response.ArticleListVO;
import com.example.pixelblog.dto.response.FeedArticleVO;
import com.example.pixelblog.dto.response.TagBriefVO;
import com.example.pixelblog.entity.Article;
import com.example.pixelblog.entity.ArticleTag;
import com.example.pixelblog.entity.Category;
import com.example.pixelblog.entity.Tag;
import com.example.pixelblog.mapper.ArticleMapper;
import com.example.pixelblog.mapper.ArticleTagMapper;
import com.example.pixelblog.mapper.CategoryMapper;
import com.example.pixelblog.mapper.TagMapper;
import com.example.pixelblog.service.impl.ArticleServiceImpl;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleMapper articleMapper;

    @Mock
    private ArticleTagMapper articleTagMapper;

    @Mock
    private TagMapper tagMapper;

    @Mock
    private CategoryMapper categoryMapper;

    private ArticleServiceImpl articleService;

    @BeforeEach
    void setUp() {
        articleService = new ArticleServiceImpl(articleTagMapper, tagMapper, categoryMapper, new MarkdownRenderer());
        ReflectionTestUtils.setField(articleService, "baseMapper", articleMapper);
        // 初始化 MyBatis-Plus Lambda 元数据缓存（LambdaUpdateWrapper 依赖）
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Article.class);
    }

    // ==================== 创建 ====================

    @Test
    void createArticle_whenSlugExists_shouldThrowConflict() {
        when(articleMapper.countBySlugIncludingDeleted("hello-pixel-world", null)).thenReturn(1L);

        final ArticleSaveRequest request = saveRequest("hello-pixel-world", "content", ArticleStatusConstants.PUBLISHED);

        assertThatThrownBy(() -> articleService.createArticle(request))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.CONFLICT.getCode());
                    assertThat(e.getMessage()).contains("slug");
                });
        verify(articleMapper, never()).insert(any(Article.class));
    }

    @Test
    void createArticle_whenPublishedWithoutPublishedAt_shouldRenderSanitizedHtmlAndSetNow() {
        when(articleMapper.countBySlugIncludingDeleted("xss-demo", null)).thenReturn(0L);
        final Article[] saved = new Article[1];
        when(articleMapper.insert(any(Article.class))).thenAnswer(invocation -> {
            final Article article = invocation.getArgument(0);
            article.setId(1001L);
            saved[0] = article;
            return 1;
        });
        when(articleMapper.selectById(1001L)).thenAnswer(invocation -> saved[0]);
        when(articleTagMapper.selectList(any())).thenReturn(List.of());

        final ArticleSaveRequest request = saveRequest("xss-demo",
                "## 标题\n\n<script>alert(1)</script>\n\n正文", ArticleStatusConstants.PUBLISHED);

        final AdminArticleDetailVO detail = articleService.createArticle(request);

        assertThat(detail.getId()).isEqualTo(1001L);
        assertThat(detail.getStatus()).isEqualTo(ArticleStatusConstants.PUBLISHED);
        assertThat(detail.getPublishedAt()).isNotNull();
        assertThat(detail.getSummary()).isNotBlank();
        assertThat(saved[0].getContentHtml()).contains("<h2>标题</h2>");
        assertThat(saved[0].getContentHtml()).doesNotContain("<script");
        assertThat(saved[0].getContentHtml()).doesNotContain("alert");
    }

    @Test
    void createArticle_whenSummaryBlank_shouldTruncateFromContentAndKeepDraftUnpublished() {
        when(articleMapper.countBySlugIncludingDeleted("long-content", null)).thenReturn(0L);
        final Article[] saved = new Article[1];
        when(articleMapper.insert(any(Article.class))).thenAnswer(invocation -> {
            final Article article = invocation.getArgument(0);
            article.setId(2002L);
            saved[0] = article;
            return 1;
        });
        when(articleMapper.selectById(2002L)).thenAnswer(invocation -> saved[0]);
        when(articleTagMapper.selectList(any())).thenReturn(List.of());

        final ArticleSaveRequest request = saveRequest("long-content", "字".repeat(300), ArticleStatusConstants.DRAFT);

        articleService.createArticle(request);

        assertThat(saved[0].getSummary()).hasSize(161).endsWith("…");
        assertThat(saved[0].getPublishedAt()).isNull();
    }

    @Test
    void createArticle_whenTagMissing_shouldThrowBadRequest() {
        when(articleMapper.countBySlugIncludingDeleted("tag-demo", null)).thenReturn(0L);
        // 请求了标签 1 和 2，但只有 1 存在
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(1L, "Java", "java")));

        final ArticleSaveRequest request = saveRequest("tag-demo", "content", ArticleStatusConstants.DRAFT);
        request.setTagIds(List.of(1L, 2L));

        assertThatThrownBy(() -> articleService.createArticle(request))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode());
                    assertThat(e.getMessage()).isEqualTo("存在无效的标签");
                });
        verify(articleMapper, never()).insert(any(Article.class));
    }

    @Test
    void createArticle_withDuplicateTagIds_shouldDeduplicateAndInsertRelations() {
        when(articleMapper.countBySlugIncludingDeleted("tag-ok", null)).thenReturn(0L);
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(1L, "Java", "java"), tag(2L, "Vue", "vue")));
        when(articleMapper.insert(any(Article.class))).thenAnswer(invocation -> {
            final Article article = invocation.getArgument(0);
            article.setId(3003L);
            return 1;
        });
        final Article stored = new Article();
        stored.setId(3003L);
        stored.setTitle("测试文章");
        stored.setSlug("tag-ok");
        stored.setStatus(ArticleStatusConstants.DRAFT);
        when(articleMapper.selectById(3003L)).thenReturn(stored);
        when(articleTagMapper.selectList(any())).thenReturn(List.of(relation(3003L, 1L), relation(3003L, 2L)));

        final ArticleSaveRequest request = saveRequest("tag-ok", "content", ArticleStatusConstants.DRAFT);
        request.setTagIds(List.of(1L, 2L, 1L, 2L));

        final AdminArticleDetailVO detail = articleService.createArticle(request);

        verify(articleTagMapper).delete(any());
        verify(articleTagMapper, times(2)).insert(any(ArticleTag.class));
        assertThat(detail.getTagIds()).containsExactly(1L, 2L);
    }

    // ==================== 更新 ====================

    @Test
    void updateArticle_whenNotExists_shouldThrowNotFound() {
        when(articleMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> articleService.updateArticle(999L,
                saveRequest("any-slug", "content", ArticleStatusConstants.DRAFT)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
    }

    @Test
    void updateArticle_whenSlugTakenByOther_shouldThrowConflict() {
        when(articleMapper.selectById(1001L)).thenReturn(publishedArticle());
        when(articleMapper.countBySlugIncludingDeleted("taken-slug", 1001L)).thenReturn(1L);

        assertThatThrownBy(() -> articleService.updateArticle(1001L,
                saveRequest("taken-slug", "content", ArticleStatusConstants.PUBLISHED)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.CONFLICT.getCode()));
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void updateArticle_whenPublishedWithoutPublishedAt_shouldKeepExistingPublishedAt() {
        final Article existing = publishedArticle();
        final LocalDateTime originalPublishedAt = existing.getPublishedAt();
        when(articleMapper.selectById(1001L)).thenReturn(existing);
        when(articleMapper.countBySlugIncludingDeleted("hello-pixel-world", 1001L)).thenReturn(0L);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);
        when(articleTagMapper.selectList(any())).thenReturn(List.of());

        final ArticleSaveRequest request = saveRequest("hello-pixel-world", "new content", ArticleStatusConstants.PUBLISHED);
        request.setTitle("新标题");

        articleService.updateArticle(1001L, request);

        assertThat(existing.getTitle()).isEqualTo("新标题");
        assertThat(existing.getPublishedAt()).isEqualTo(originalPublishedAt);
    }

    @Test
    void updateArticle_whenDraft_shouldNotForcePublishedAt() {
        final Article existing = publishedArticle();
        existing.setStatus(ArticleStatusConstants.DRAFT);
        existing.setPublishedAt(null);
        when(articleMapper.selectById(1001L)).thenReturn(existing);
        when(articleMapper.countBySlugIncludingDeleted("hello-pixel-world", 1001L)).thenReturn(0L);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);
        when(articleTagMapper.selectList(any())).thenReturn(List.of());

        final AdminArticleDetailVO detail = articleService.updateArticle(1001L,
                saveRequest("hello-pixel-world", "content", ArticleStatusConstants.DRAFT));

        assertThat(detail.getPublishedAt()).isNull();
    }

    // ==================== 前台详情 / 列表 / 归档 ====================

    @Test
    void getPublishedBySlug_whenMissing_shouldThrowNotFound() {
        // ServiceImpl.getOne 内部调用两参 selectOne(wrapper, true)
        when(articleMapper.selectOne(any(), anyBoolean())).thenReturn(null);

        assertThatThrownBy(() -> articleService.getPublishedBySlug("nope"))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode());
                    assertThat(e.getMessage()).isEqualTo("文章不存在或未发布");
                });
    }

    @Test
    void getPublishedBySlug_whenPublished_shouldIncrementViewCountAndAssembleDetail() {
        // 主查询走 selectOne(wrapper, true)；相邻文章查询走 selectOne(wrapper, false)（未桩则返回 null）
        when(articleMapper.selectOne(any(), eq(true))).thenReturn(publishedArticle());
        when(articleMapper.update(isNull(), any())).thenReturn(1);

        final Category category = new Category();
        category.setId(1L);
        category.setName("随笔");
        category.setSlug("essay");
        when(categoryMapper.selectById(1L)).thenReturn(category);
        when(articleTagMapper.selectList(any())).thenReturn(List.of(relation(1001L, 1L), relation(1001L, 2L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(1L, "Java", "java"), tag(2L, "Vue", "vue")));

        final ArticleDetailVO detail = articleService.getPublishedBySlug("hello-pixel-world");

        assertThat(detail.getViewCount()).isEqualTo(6);
        assertThat(detail.getContentHtml()).isEqualTo("<h1>md</h1>");
        assertThat(detail.getCategory().getName()).isEqualTo("随笔");
        assertThat(detail.getTags()).extracting(TagBriefVO::getName).containsExactly("Java", "Vue");
        verify(articleMapper).update(isNull(), any());
    }

    @Test
    void getPublishedBySlug_shouldIncludeAdjacentArticles() {
        when(articleMapper.selectOne(any(), eq(true))).thenReturn(publishedArticle());
        when(articleMapper.update(isNull(), any())).thenReturn(1);
        when(articleTagMapper.selectList(any())).thenReturn(List.of());
        final Article prev = new Article();
        prev.setSlug("prev-post");
        prev.setTitle("上一篇标题");
        // 相邻查询走 selectOne(wrapper, false)：第一次为「上一篇」，第二次为「下一篇」（无则 null）
        when(articleMapper.selectOne(any(), eq(false))).thenReturn(prev, null);

        final ArticleDetailVO detail = articleService.getPublishedBySlug("hello-pixel-world");

        assertThat(detail.getPrev()).isNotNull();
        assertThat(detail.getPrev().getSlug()).isEqualTo("prev-post");
        assertThat(detail.getPrev().getTitle()).isEqualTo("上一篇标题");
        assertThat(detail.getNext()).isNull();
    }

    @Test
    void pagePublished_whenCategorySlugNotFound_shouldReturnEmptyPageWithoutQuerying() {
        when(categoryMapper.selectOne(any())).thenReturn(null);

        final ArticleQueryDTO query = new ArticleQueryDTO();
        query.setCategory("not-exists");

        final PageResult<ArticleListVO> result = articleService.pagePublished(query);

        assertThat(result.getTotal()).isZero();
        assertThat(result.getList()).isEmpty();
        verify(articleMapper, never()).selectPage(any(), any());
    }

    @Test
    void pagePublished_whenTagSlugNotFound_shouldReturnEmptyPageWithoutQuerying() {
        when(tagMapper.selectOne(any())).thenReturn(null);

        final ArticleQueryDTO query = new ArticleQueryDTO();
        query.setTag("no-such-tag");

        final PageResult<ArticleListVO> result = articleService.pagePublished(query);

        assertThat(result.getList()).isEmpty();
        verify(articleMapper, never()).selectPage(any(), any());
    }

    @Test
    void pagePublished_withKeywordAndCategory_shouldAssembleList() {
        final Category category = new Category();
        category.setId(1L);
        category.setName("随笔");
        category.setSlug("essay");
        when(categoryMapper.selectOne(any())).thenReturn(category);
        when(articleMapper.selectPage(any(Page.class), any())).thenAnswer(invocation -> {
            final Page<Article> page = invocation.getArgument(0);
            page.setRecords(List.of(publishedArticle()));
            page.setTotal(1);
            return page;
        });
        when(categoryMapper.selectBatchIds(any())).thenReturn(List.of(category));
        when(articleTagMapper.selectList(any())).thenReturn(List.of(relation(1001L, 1L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(1L, "Java", "java")));

        final ArticleQueryDTO query = new ArticleQueryDTO();
        query.setKeyword("像素");
        query.setCategory("essay");

        final PageResult<ArticleListVO> result = articleService.pagePublished(query);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getPage()).isEqualTo(1);
        assertThat(result.getSize()).isEqualTo(10);
        final ArticleListVO vo = result.getList().get(0);
        assertThat(vo.getTitle()).isEqualTo("Hello Pixel World");
        assertThat(vo.getCategory().getSlug()).isEqualTo("essay");
        assertThat(vo.getTags()).hasSize(1);
    }

    @Test
    void listArchives_shouldGroupByYearDescending() {
        when(articleMapper.selectArchiveArticles(ArticleStatusConstants.PUBLISHED)).thenReturn(List.of(
                archive(1L, "A", LocalDateTime.of(2026, 11, 1, 10, 0)),
                archive(2L, "B", LocalDateTime.of(2026, 2, 1, 10, 0)),
                archive(3L, "C", LocalDateTime.of(2025, 6, 1, 10, 0))));

        final List<ArchiveYearVO> result = articleService.listArchives();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getYear()).isEqualTo(2026);
        assertThat(result.get(0).getCount()).isEqualTo(2);
        assertThat(result.get(0).getArticles()).hasSize(2);
        assertThat(result.get(1).getYear()).isEqualTo(2025);
        assertThat(result.get(1).getCount()).isEqualTo(1);
    }

    // ==================== 内容分发 / 机器可读 ====================

    @Test
    void listFeedArticles_shouldAssembleContentAndStats() {
        when(articleMapper.selectList(any())).thenReturn(List.of(publishedArticle()));
        final Category category = new Category();
        category.setId(1L);
        category.setName("随笔");
        category.setSlug("essay");
        when(categoryMapper.selectBatchIds(any())).thenReturn(List.of(category));
        when(articleTagMapper.selectList(any())).thenReturn(List.of(relation(1001L, 1L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(1L, "Java", "java")));

        final List<FeedArticleVO> result = articleService.listFeedArticles();

        assertThat(result).hasSize(1);
        final FeedArticleVO vo = result.get(0);
        assertThat(vo.getSlug()).isEqualTo("hello-pixel-world");
        assertThat(vo.getContentMd()).isEqualTo("# md");
        assertThat(vo.getContentHtml()).isEqualTo("<h1>md</h1>");
        assertThat(vo.getCategory().getName()).isEqualTo("随笔");
        assertThat(vo.getTags()).hasSize(1);
        assertThat(vo.getWordCount()).isGreaterThan(0);
        assertThat(vo.getReadingMinutes()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void getPublishedMarkdown_whenMissing_shouldThrowNotFound() {
        when(articleMapper.selectOne(any(), eq(false))).thenReturn(null);

        assertThatThrownBy(() -> articleService.getPublishedMarkdown("nope"))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
    }

    @Test
    void getPublishedMarkdown_whenExists_shouldReturnContentMd() {
        when(articleMapper.selectOne(any(), eq(false))).thenReturn(publishedArticle());

        assertThat(articleService.getPublishedMarkdown("hello-pixel-world")).isEqualTo("# md");
    }

    // ==================== 删除 ====================

    @Test
    void deleteArticle_whenExists_shouldRemoveById() {
        when(articleMapper.selectById(1001L)).thenReturn(publishedArticle());

        articleService.deleteArticle(1001L);

        verify(articleMapper).deleteById(1001L);
    }

    @Test
    void deleteArticle_whenMissing_shouldThrowNotFound() {
        when(articleMapper.selectById(404L)).thenReturn(null);

        assertThatThrownBy(() -> articleService.deleteArticle(404L))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(articleMapper, never()).deleteById(404L);
    }

    // ==================== 置顶 ====================

    @Test
    void pinArticle_whenNotPinned_shouldSetPinnedAt() {
        when(articleMapper.selectById(1001L)).thenReturn(publishedArticle());
        when(articleMapper.update(isNull(), any())).thenReturn(1);

        articleService.pinArticle(1001L);

        // 只允许精确更新（update wrapper），不能走部分实体的 updateById
        verify(articleMapper).update(isNull(), any());
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void pinArticle_whenAlreadyPinned_shouldSkip() {
        final Article pinned = publishedArticle();
        pinned.setPinnedAt(LocalDateTime.of(2026, 12, 1, 10, 0));
        when(articleMapper.selectById(1001L)).thenReturn(pinned);

        articleService.pinArticle(1001L);

        verify(articleMapper, never()).update(any(), any());
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void unpinArticle_whenPinned_shouldClearPinnedAt() {
        final Article pinned = publishedArticle();
        pinned.setPinnedAt(LocalDateTime.of(2026, 12, 1, 10, 0));
        when(articleMapper.selectById(1001L)).thenReturn(pinned);
        when(articleMapper.update(isNull(), any())).thenReturn(1);

        articleService.unpinArticle(1001L);

        verify(articleMapper).update(isNull(), any());
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void unpinArticle_whenNotPinned_shouldSkip() {
        when(articleMapper.selectById(1001L)).thenReturn(publishedArticle());

        articleService.unpinArticle(1001L);

        verify(articleMapper, never()).update(any(), any());
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void pinArticle_whenMissing_shouldThrowNotFound() {
        when(articleMapper.selectById(404L)).thenReturn(null);

        assertThatThrownBy(() -> articleService.pinArticle(404L))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.NOT_FOUND.getCode()));
        verify(articleMapper, never()).update(any(), any());
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    // ==================== 辅助 ====================

    private ArticleSaveRequest saveRequest(final String slug, final String contentMd, final String status) {
        final ArticleSaveRequest request = new ArticleSaveRequest();
        request.setTitle("测试文章");
        request.setSlug(slug);
        request.setContentMd(contentMd);
        request.setStatus(status);
        return request;
    }

    private Article publishedArticle() {
        final Article article = new Article();
        article.setId(1001L);
        article.setTitle("Hello Pixel World");
        article.setSlug("hello-pixel-world");
        article.setSummary("摘要");
        article.setContentMd("# md");
        article.setContentHtml("<h1>md</h1>");
        article.setCategoryId(1L);
        article.setStatus(ArticleStatusConstants.PUBLISHED);
        article.setPublishedAt(LocalDateTime.of(2026, 1, 1, 8, 0));
        article.setViewCount(5);
        return article;
    }

    private ArticleTag relation(final Long articleId, final Long tagId) {
        final ArticleTag relation = new ArticleTag();
        relation.setArticleId(articleId);
        relation.setTagId(tagId);
        return relation;
    }

    private Tag tag(final Long id, final String name, final String slug) {
        final Tag tag = new Tag();
        tag.setId(id);
        tag.setName(name);
        tag.setSlug(slug);
        return tag;
    }

    private ArchiveArticleVO archive(final Long id, final String title, final LocalDateTime publishedAt) {
        final ArchiveArticleVO vo = new ArchiveArticleVO();
        vo.setId(id);
        vo.setTitle(title);
        vo.setSlug(title.toLowerCase());
        vo.setPublishedAt(publishedAt);
        return vo;
    }
}
