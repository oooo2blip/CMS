package com.cms.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.blog.entity.ArticleLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ArticleLikeMapper extends BaseMapper<ArticleLike> {

    int countByArticleIdAndUserId(@Param("articleId") Long articleId, @Param("userId") Long userId);

    int deleteByArticleIdAndUserId(@Param("articleId") Long articleId, @Param("userId") Long userId);
}
