package com.example.pixelblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.dto.request.AdminArticleQueryDTO;
import com.example.pixelblog.dto.request.ArticleQueryDTO;
import com.example.pixelblog.dto.request.ArticleSaveRequest;
import com.example.pixelblog.dto.response.AdminArticleDetailVO;
import com.example.pixelblog.dto.response.AdminArticleListVO;
import com.example.pixelblog.dto.response.ArchiveYearVO;
import com.example.pixelblog.dto.response.ArticleDetailVO;
import com.example.pixelblog.dto.response.ArticleListVO;
import com.example.pixelblog.dto.response.FeedArticleVO;
import com.example.pixelblog.entity.Article;

import java.util.List;

/**
 * 文章服务
 */
public interface ArticleService extends IService<Article> {

    // ==================== 前台 ====================

    /**
     * 前台文章列表：仅已发布，支持关键词 / 分类 slug / 标签 slug 筛选与分页
     */
    PageResult<ArticleListVO> pagePublished(ArticleQueryDTO query);

    /**
     * 前台文章详情：按 slug 查询已发布文章，浏览量 +1；草稿或不存在抛 40400
     */
    ArticleDetailVO getPublishedBySlug(String slug);

    /**
     * 归档：已发布文章按年分组（年、文章均倒序）
     */
    List<ArchiveYearVO> listArchives();

    // ==================== 内容分发 / 机器可读 ====================

    /**
     * 全部已发布文章（按发布时间倒序，含 Markdown 原文、HTML、分类、标签、字数与阅读时长）
     * <p>供 RSS / sitemap / llms.txt / posts.json(l) 等机器端点使用</p>
     */
    List<FeedArticleVO> listFeedArticles();

    /**
     * 单篇已发布文章的 Markdown 原文（供 .md 机器入口）；草稿或不存在抛 40400
     */
    String getPublishedMarkdown(String slug);

    /**
     * 已发布文章总数
     */
    long countPublished();

    // ==================== 后台 ====================

    /**
     * 后台文章列表（含草稿，可按状态 / 分类 / 关键词筛选）
     */
    PageResult<AdminArticleListVO> pageAdmin(AdminArticleQueryDTO query);

    /**
     * 后台文章详情（编辑回显）
     */
    AdminArticleDetailVO getAdminDetail(Long id);

    /**
     * 创建文章：渲染并清洗正文、生成摘要、维护标签关联
     */
    AdminArticleDetailVO createArticle(ArticleSaveRequest request);

    /**
     * 更新文章
     */
    AdminArticleDetailVO updateArticle(Long id, ArticleSaveRequest request);

    /**
     * 删除文章（逻辑删除）
     */
    void deleteArticle(Long id);

    /**
     * 置顶文章（记录置顶时间；已置顶则忽略）
     */
    void pinArticle(Long id);

    /**
     * 取消置顶（清除置顶时间；未置顶则忽略）
     */
    void unpinArticle(Long id);
}
