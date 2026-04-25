package com.cms.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.blog.entity.Article;
import com.cms.blog.vo.ArchiveVO;
import com.cms.blog.vo.ArticleArchiveVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    List<Article> selectByTagId(@Param("tagId") Long tagId);

    List<Long> searchByFts(@Param("keyword") String keyword);

    int incrementViewCount(@Param("id") Long id);

    int incrementCommentCount(@Param("id") Long id);

    int decrementCommentCount(@Param("id") Long id);

    List<ArchiveVO> selectArchives();

    List<ArticleArchiveVO> selectArticlesByYearMonth(@Param("year") String year, @Param("month") String month);
}
