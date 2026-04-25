package com.cms.blog.vo;

import lombok.Data;

@Data
public class DateStatisticsVO {

    private String date;
    private Long articleCount;
    private Long commentCount;
    private Long viewCount;
}
