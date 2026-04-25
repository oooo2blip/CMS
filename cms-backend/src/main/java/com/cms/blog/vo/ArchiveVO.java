package com.cms.blog.vo;

import lombok.Data;

import java.util.List;

@Data
public class ArchiveVO {

    private String year;

    private String month;

    private String yearMonth;

    private Long count;

    private List<ArticleArchiveVO> articles;
}
