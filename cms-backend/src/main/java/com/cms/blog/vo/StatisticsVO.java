package com.cms.blog.vo;

import lombok.Data;

@Data
public class StatisticsVO {

    private Long totalArticles;
    private Long publishedArticles;
    private Long draftArticles;
    private Long totalComments;
    private Long approvedComments;
    private Long totalUsers;
    private Long totalViews;
    private Long todayViews;
}
