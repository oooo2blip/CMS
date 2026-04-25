package com.cms.blog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("article_like")
public class ArticleLike extends BaseEntity {

    private Long articleId;

    private Long userId;

    private LocalDateTime createdAt;
}
