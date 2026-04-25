package com.cms.blog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.blog.entity.Article;
import com.cms.blog.entity.ArticleLike;
import com.cms.blog.mapper.ArticleLikeMapper;
import com.cms.blog.mapper.ArticleMapper;
import com.cms.blog.service.ArticleLikeService;
import com.cms.blog.vo.LikeToggleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ArticleLikeServiceImpl extends ServiceImpl<ArticleLikeMapper, ArticleLike> implements ArticleLikeService {

    private final ArticleMapper articleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LikeToggleVO toggleLike(Long articleId, Long userId) {
        int count = baseMapper.countByArticleIdAndUserId(articleId, userId);
        boolean isLiked = count > 0;

        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }

        if (isLiked) {
            baseMapper.deleteByArticleIdAndUserId(articleId, userId);
            if (article.getLikeCount() != null && article.getLikeCount() > 0) {
                article.setLikeCount(article.getLikeCount() - 1);
            }
        } else {
            ArticleLike like = new ArticleLike();
            like.setArticleId(articleId);
            like.setUserId(userId);
            like.setCreatedAt(LocalDateTime.now());
            like.setUpdatedAt(LocalDateTime.now());
            like.setDeleted(0);
            baseMapper.insert(like);
            article.setLikeCount((article.getLikeCount() == null ? 0 : article.getLikeCount()) + 1);
        }

        articleMapper.updateById(article);

        return new LikeToggleVO(!isLiked, article.getLikeCount());
    }

    @Override
    public boolean checkLikeStatus(Long articleId, Long userId) {
        int count = baseMapper.countByArticleIdAndUserId(articleId, userId);
        return count > 0;
    }

    @Override
    public Map<Long, Boolean> checkLikeStatusBatch(Long userId, List<Long> articleIds) {
        Map<Long, Boolean> result = new HashMap<>();
        if (articleIds == null || articleIds.isEmpty()) {
            return result;
        }

        List<Long> likedArticleIds = getLikedArticleIds(userId, articleIds);
        Set<Long> likedSet = new HashSet<>(likedArticleIds);

        for (Long articleId : articleIds) {
            result.put(articleId, likedSet.contains(articleId));
        }

        return result;
    }

    @Override
    public List<Long> getLikedArticleIds(Long userId, List<Long> articleIds) {
        return baseMapper.selectLikedArticleIds(userId, articleIds);
    }
}
