package com.cms.blog.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("comment")
public class Comment extends BaseEntity {

    private String content;

    private Long articleId;

    private Long userId;

    private Long parentId;

    private Long replyUserId;

    private Integer status;

    private Integer likeCount;

    @TableField(exist = false)
    private User user;

    @TableField(exist = false)
    private User replyUser;

    @TableField(exist = false)
    private List<Comment> children;
}
