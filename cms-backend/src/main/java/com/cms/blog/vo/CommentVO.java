package com.cms.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {

    private Long id;
    private String content;
    private Long articleId;
    private Long userId;
    private Long parentId;
    private Long replyUserId;
    private Integer status;
    private Integer likeCount;
    private LocalDateTime createdAt;

    private UserVO user;
    private UserVO replyUser;
    private List<CommentVO> children;
}
