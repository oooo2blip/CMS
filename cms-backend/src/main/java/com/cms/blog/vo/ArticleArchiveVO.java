package com.cms.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleArchiveVO {

    private Long id;

    private String title;

    private String summary;

    private LocalDateTime createdAt;

    private String createdDate;
}
