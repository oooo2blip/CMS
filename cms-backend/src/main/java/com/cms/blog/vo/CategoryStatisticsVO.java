package com.cms.blog.vo;

import lombok.Data;

@Data
public class CategoryStatisticsVO {

    private Long categoryId;
    private String categoryName;
    private Long articleCount;
}
