package com.cms.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.blog.dto.ArticleDTO;
import com.cms.blog.entity.Article;
import com.cms.blog.entity.ArticleTag;
import com.cms.blog.entity.Category;
import com.cms.blog.entity.Tag;
import com.cms.blog.entity.ViewRecord;
import com.cms.blog.exception.BusinessException;
import com.cms.blog.mapper.ArticleMapper;
import com.cms.blog.mapper.ArticleTagMapper;
import com.cms.blog.mapper.CategoryMapper;
import com.cms.blog.mapper.TagMapper;
import com.cms.blog.mapper.UserMapper;
import com.cms.blog.mapper.ViewRecordMapper;
import com.cms.blog.service.ArticleService;
import com.cms.blog.service.TagService;
import com.cms.blog.util.MarkdownUtil;
import com.cms.blog.vo.ArchiveVO;
import com.cms.blog.vo.ArticleArchiveVO;
import com.cms.blog.vo.ArticleVO;
import com.cms.blog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    private final MarkdownUtil markdownUtil;
    private final TagService tagService;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final TagMapper tagMapper;
    private final ViewRecordMapper viewRecordMapper;
    private final ArticleTagMapper articleTagMapper;

    @Override
    public Page<ArticleVO> pagePublishedArticles(Page<Article> page, Long categoryId, Long tagId, String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1);

        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        
        List<Long> ftsArticleIds = null;
        if (StringUtils.hasText(keyword)) {
            ftsArticleIds = baseMapper.searchByFts(keyword);
            if (!ftsArticleIds.isEmpty()) {
                wrapper.in(Article::getId, ftsArticleIds);
            } else {
                wrapper.and(w -> w
                        .like(Article::getTitle, keyword)
                        .or()
                        .like(Article::getSummary, keyword)
                );
            }
        }

        if (ftsArticleIds != null && !ftsArticleIds.isEmpty()) {
            final List<Long> finalIds = ftsArticleIds;
            List<Article> articles = baseMapper.selectBatchIds(ftsArticleIds);
            articles.sort((a, b) -> {
                int idxA = finalIds.indexOf(a.getId());
                int idxB = finalIds.indexOf(b.getId());
                if (idxA == -1) idxA = finalIds.size();
                if (idxB == -1) idxB = finalIds.size();
                return Integer.compare(idxA, idxB);
            });
            
            Page<Article> articlePage = new Page<>(page.getCurrent(), page.getSize());
            articlePage.setTotal(articles.size());
            
            int start = (int) ((page.getCurrent() - 1) * page.getSize());
            int end = Math.min(start + (int) page.getSize(), articles.size());
            if (start > end) start = end;
            articlePage.setRecords(articles.subList(start, end));
            
            Page<ArticleVO> voPage = new Page<>();
            BeanUtils.copyProperties(articlePage, voPage);
            voPage.setRecords(articlePage.getRecords().stream()
                    .map(article -> toArticleVOWithHighlight(article, keyword))
                    .collect(Collectors.toList()));
            
            return voPage;
        } else {
            wrapper.orderByDesc(Article::getIsTop)
                    .orderByDesc(Article::getCreatedAt);
            
            Page<Article> articlePage;
            
            if (tagId != null) {
                List<Long> articleIds = baseMapper.selectByTagId(tagId).stream()
                        .map(Article::getId)
                        .collect(Collectors.toList());
                if (!articleIds.isEmpty()) {
                    wrapper.in(Article::getId, articleIds);
                }
                articlePage = this.page(page, wrapper);
            } else {
                articlePage = this.page(page, wrapper);
            }
            
            Page<ArticleVO> voPage = new Page<>();
            BeanUtils.copyProperties(articlePage, voPage);
            voPage.setRecords(articlePage.getRecords().stream()
                    .map(article -> toArticleVOWithHighlight(article, keyword))
                    .collect(Collectors.toList()));
            
            return voPage;
        }
    }

    private ArticleVO toArticleVOWithHighlight(Article article, String keyword) {
        ArticleVO vo = toArticleVO(article);
        if (StringUtils.hasText(keyword)) {
            vo.setHighlightTitle(markdownUtil.highlightKeyword(vo.getTitle(), keyword));
            vo.setHighlightSummary(markdownUtil.highlightKeyword(vo.getSummary(), keyword));
            vo.setHighlightContent(markdownUtil.highlightKeyword(vo.getContent(), keyword));
        }
        return vo;
    }

    @Override
    public ArticleVO getPublishedArticle(Long id, String ip) {
        Article article = this.lambdaQuery()
                .eq(Article::getId, id)
                .eq(Article::getStatus, 1)
                .one();

        if (article == null) {
            throw new BusinessException("文章不存在或未发布");
        }

        if (checkViewRecord(id, ip)) {
            incrementViewCount(id);
            ViewRecord record = new ViewRecord();
            record.setArticleId(id);
            record.setIp(ip);
            record.setViewDate(LocalDate.now());
            record.setCreatedAt(LocalDateTime.now());
            viewRecordMapper.insert(record);
        }

        return toArticleVO(article);
    }

    @Override
    public Page<ArticleVO> pageArticles(Page<Article> page, Long categoryId, Integer status, String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();

        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Article::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Article::getTitle, keyword)
                    .or()
                    .like(Article::getSummary, keyword)
            );
        }

        wrapper.orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getCreatedAt);

        Page<Article> articlePage = this.page(page, wrapper);

        Page<ArticleVO> voPage = new Page<>();
        BeanUtils.copyProperties(articlePage, voPage);
        voPage.setRecords(articlePage.getRecords().stream()
                .map(this::toArticleVO)
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public ArticleVO getArticleDetail(Long id) {
        Article article = this.getById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        return toArticleVO(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO createArticle(ArticleDTO articleDTO, Long userId) {
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);
        article.setUserId(userId);
        article.setViewCount(0);
        article.setCommentCount(0);
        article.setLikeCount(0);

        if (article.getStatus() == null) {
            article.setStatus(0);
        }
        if (article.getIsTop() == null) {
            article.setIsTop(0);
        }

        if (StringUtils.hasText(article.getContent())) {
            article.setContentHtml(markdownUtil.toHtml(article.getContent()));
            if (!StringUtils.hasText(article.getSummary())) {
                article.setSummary(markdownUtil.extractSummary(article.getContent(), 200));
            }
            article.setToc(markdownUtil.parseTocToJson(article.getContent()));
        }

        this.save(article);

        if (!CollectionUtils.isEmpty(articleDTO.getTagIds())) {
            tagService.saveArticleTags(article.getId(), articleDTO.getTagIds());
        }

        return toArticleVO(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO updateArticle(Long id, ArticleDTO articleDTO) {
        Article article = this.getById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        BeanUtils.copyProperties(articleDTO, article);

        if (StringUtils.hasText(article.getContent())) {
            article.setContentHtml(markdownUtil.toHtml(article.getContent()));
            if (!StringUtils.hasText(article.getSummary())) {
                article.setSummary(markdownUtil.extractSummary(article.getContent(), 200));
            }
            article.setToc(markdownUtil.parseTocToJson(article.getContent()));
        }

        this.updateById(article);

        if (articleDTO.getTagIds() != null) {
            tagService.saveArticleTags(article.getId(), articleDTO.getTagIds());
        }

        return toArticleVO(this.getById(id));
    }

    @Override
    public boolean updateArticleStatus(Long id, Integer status) {
        Article article = this.getById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        article.setStatus(status);
        return this.updateById(article);
    }

    @Override
    public boolean toggleTop(Long id) {
        Article article = this.getById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        article.setIsTop(article.getIsTop() == 1 ? 0 : 1);
        return this.updateById(article);
    }

    @Override
    public List<ArticleVO> getRecentArticles(int limit) {
        List<Article> articles = this.lambdaQuery()
                .eq(Article::getStatus, 1)
                .orderByDesc(Article::getCreatedAt)
                .last("LIMIT " + limit)
                .list();
        return articles.stream()
                .map(this::toArticleVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ArticleVO> getHotArticles(int limit) {
        List<Article> articles = this.lambdaQuery()
                .eq(Article::getStatus, 1)
                .orderByDesc(Article::getViewCount)
                .last("LIMIT " + limit)
                .list();
        return articles.stream()
                .map(this::toArticleVO)
                .collect(Collectors.toList());
    }

    @Override
    public ArticleVO toArticleVO(Article article) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);

        if (article.getCategoryId() != null) {
            Category category = categoryMapper.selectById(article.getCategoryId());
            vo.setCategory(category);
        }

        if (article.getUserId() != null) {
            var user = userMapper.selectById(article.getUserId());
            if (user != null) {
                UserVO userVO = new UserVO();
                BeanUtils.copyProperties(user, userVO);
                vo.setAuthor(userVO);
            }
        }

        List<Tag> tags = tagMapper.selectByArticleId(article.getId());
        vo.setTags(tags);

        return vo;
    }

    @Override
    public void incrementViewCount(Long id) {
        baseMapper.incrementViewCount(id);
    }

    @Override
    public boolean checkViewRecord(Long articleId, String ip) {
        int count = viewRecordMapper.countByArticleIdAndIpAndDate(articleId, ip, LocalDate.now());
        return count == 0;
    }

    @Override
    public List<ArchiveVO> getArchives() {
        List<ArchiveVO> archives = baseMapper.selectArchives();
        for (ArchiveVO archive : archives) {
            List<ArticleArchiveVO> articles = baseMapper.selectArticlesByYearMonth(archive.getYear(), archive.getMonth());
            archive.setArticles(articles);
        }
        return archives;
    }
}
