package com.cms.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.blog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    List<Article> selectByTagId(@Param("tagId") Long tagId);

    int incrementViewCount(@Param("id") Long id);

    int incrementCommentCount(@Param("id") Long id);

    int decrementCommentCount(@Param("id") Long id);
}
