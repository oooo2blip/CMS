package com.cms.blog.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("article")
public class Article extends BaseEntity {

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

    @TableField(exist = false)
    private Category category;

    @TableField(exist = false)
    private User author;

    @TableField(exist = false)
    private List<Tag> tags;
}
