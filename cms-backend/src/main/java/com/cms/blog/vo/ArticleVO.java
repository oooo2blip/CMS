package com.cms.blog.vo;

import com.cms.blog.entity.Category;
import com.cms.blog.entity.Tag;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleVO {

    private Long id;
    private String title;
    private String summary;
    private String content;
    private String contentHtml;
    private String toc;
    private String coverImage;
    private Long categoryId;
    private Long userId;
    private Integer status;
    private Integer isTop;
    private Integer viewCount;
    private Integer commentCount;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String highlightTitle;
    private String highlightSummary;
    private String highlightContent;

    private Category category;
    private UserVO author;
    private List<Tag> tags;
}
