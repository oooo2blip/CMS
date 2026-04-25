package com.cms.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.blog.entity.ArticleLike;
import com.cms.blog.vo.LikeToggleVO;

import java.util.List;
import java.util.Map;

public interface ArticleLikeService extends IService<ArticleLike> {

    LikeToggleVO toggleLike(Long articleId, Long userId);

    boolean checkLikeStatus(Long articleId, Long userId);

    Map<Long, Boolean> checkLikeStatusBatch(Long userId, List<Long> articleIds);

    List<Long> getLikedArticleIds(Long userId, List<Long> articleIds);
}
