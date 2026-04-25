package com.cms.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.blog.entity.ArticleLike;
import com.cms.blog.vo.LikeToggleVO;

public interface ArticleLikeService extends IService<ArticleLike> {

    LikeToggleVO toggleLike(Long articleId, Long userId);

    boolean checkLikeStatus(Long articleId, Long userId);
}
