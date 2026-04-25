package com.cms.blog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("article_tag")
public class ArticleTag implements Serializable {

    private Long id;

    private Long articleId;

    private Long tagId;

    private LocalDateTime createdAt;
}
