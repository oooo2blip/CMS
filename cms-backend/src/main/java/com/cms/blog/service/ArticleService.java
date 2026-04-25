package com.cms.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.blog.dto.ArticleDTO;
import com.cms.blog.entity.Article;
import com.cms.blog.vo.ArchiveVO;
import com.cms.blog.vo.ArticleVO;

import java.util.List;

public interface ArticleService extends IService<Article> {

    Page<ArticleVO> pagePublishedArticles(Page<Article> page, Long categoryId, Long tagId, String keyword);

    ArticleVO getPublishedArticle(Long id, String ip);

    Page<ArticleVO> pageArticles(Page<Article> page, Long categoryId, Integer status, String keyword);

    ArticleVO getArticleDetail(Long id);

    ArticleVO createArticle(ArticleDTO articleDTO, Long userId);

    ArticleVO updateArticle(Long id, ArticleDTO articleDTO);

    boolean updateArticleStatus(Long id, Integer status);

    boolean toggleTop(Long id);

    List<ArticleVO> getRecentArticles(int limit);

    List<ArticleVO> getHotArticles(int limit);

    ArticleVO toArticleVO(Article article);

    void incrementViewCount(Long id);

    boolean checkViewRecord(Long articleId, String ip);

    List<ArchiveVO> getArchives();
}
