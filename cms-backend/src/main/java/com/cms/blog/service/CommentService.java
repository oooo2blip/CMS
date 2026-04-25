package com.cms.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.blog.dto.CommentDTO;
import com.cms.blog.entity.Comment;
import com.cms.blog.vo.CommentVO;

import java.util.List;

public interface CommentService extends IService<Comment> {

    List<CommentVO> getCommentsByArticleId(Long articleId);

    Page<Comment> pageComments(Page<Comment> page, Long articleId, Integer status);

    CommentVO createComment(CommentDTO commentDTO, Long userId);

    boolean updateCommentStatus(Long id, Integer status);

    boolean deleteComment(Long id);

    List<CommentVO> buildTree(List<Comment> comments);

    CommentVO toCommentVO(Comment comment);
}
