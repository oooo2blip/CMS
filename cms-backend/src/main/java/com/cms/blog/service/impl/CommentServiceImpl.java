package com.cms.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.blog.dto.CommentDTO;
import com.cms.blog.entity.Article;
import com.cms.blog.entity.Comment;
import com.cms.blog.entity.User;
import com.cms.blog.exception.BusinessException;
import com.cms.blog.mapper.ArticleMapper;
import com.cms.blog.mapper.CommentMapper;
import com.cms.blog.mapper.UserMapper;
import com.cms.blog.service.CommentService;
import com.cms.blog.vo.CommentVO;
import com.cms.blog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final UserMapper userMapper;
    private final ArticleMapper articleMapper;

    @Override
    public List<CommentVO> getCommentsByArticleId(Long articleId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getArticleId, articleId)
                .eq(Comment::getStatus, 1)
                .orderByAsc(Comment::getCreatedAt);

        List<Comment> comments = this.list(wrapper);
        return buildTree(comments);
    }

    @Override
    public Page<Comment> pageComments(Page<Comment> page, Long articleId, Integer status) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();

        if (articleId != null) {
            wrapper.eq(Comment::getArticleId, articleId);
        }
        if (status != null) {
            wrapper.eq(Comment::getStatus, status);
        }

        wrapper.orderByDesc(Comment::getCreatedAt);

        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO createComment(CommentDTO commentDTO, Long userId) {
        Article article = articleMapper.selectById(commentDTO.getArticleId());
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        if (commentDTO.getParentId() != null && commentDTO.getParentId() > 0) {
            Comment parent = this.getById(commentDTO.getParentId());
            if (parent == null) {
                throw new BusinessException("父评论不存在");
            }
        }

        if (commentDTO.getReplyUserId() != null && commentDTO.getReplyUserId() > 0) {
            User replyUser = userMapper.selectById(commentDTO.getReplyUserId());
            if (replyUser == null) {
                throw new BusinessException("被回复用户不存在");
            }
        }

        Comment comment = new Comment();
        BeanUtils.copyProperties(commentDTO, comment);
        comment.setUserId(userId);
        comment.setStatus(1);
        comment.setLikeCount(0);

        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }

        this.save(comment);

        articleMapper.incrementCommentCount(article.getId());

        return toCommentVO(comment);
    }

    @Override
    public boolean updateCommentStatus(Long id, Integer status) {
        Comment comment = this.getById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        comment.setStatus(status);
        return this.updateById(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComment(Long id) {
        Comment comment = this.getById(id);
        if (comment == null) {
            return false;
        }

        List<Long> idsToDelete = new ArrayList<>();
        idsToDelete.add(id);

        findChildrenIds(id, idsToDelete);

        int deleteCount = idsToDelete.size();
        this.removeByIds(idsToDelete);

        articleMapper.decrementCommentCount(comment.getArticleId());

        return true;
    }

    private void findChildrenIds(Long parentId, List<Long> ids) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, parentId);
        List<Comment> children = this.list(wrapper);

        for (Comment child : children) {
            ids.add(child.getId());
            findChildrenIds(child.getId(), ids);
        }
    }

    @Override
    public List<CommentVO> buildTree(List<Comment> comments) {
        if (CollectionUtils.isEmpty(comments)) {
            return new ArrayList<>();
        }

        List<CommentVO> vos = comments.stream()
                .map(this::toCommentVO)
                .collect(Collectors.toList());

        Map<Long, CommentVO> voMap = new HashMap<>();
        for (CommentVO vo : vos) {
            voMap.put(vo.getId(), vo);
        }

        List<CommentVO> roots = new ArrayList<>();

        for (CommentVO vo : vos) {
            if (vo.getParentId() == null || vo.getParentId() == 0) {
                roots.add(vo);
            } else {
                CommentVO parent = voMap.get(vo.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(vo);
                }
            }
        }

        return roots;
    }

    @Override
    public CommentVO toCommentVO(Comment comment) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(comment, vo);

        if (comment.getUserId() != null) {
            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                UserVO userVO = new UserVO();
                BeanUtils.copyProperties(user, userVO);
                vo.setUser(userVO);
            }
        }

        if (comment.getReplyUserId() != null && comment.getReplyUserId() > 0) {
            User replyUser = userMapper.selectById(comment.getReplyUserId());
            if (replyUser != null) {
                UserVO userVO = new UserVO();
                BeanUtils.copyProperties(replyUser, userVO);
                vo.setReplyUser(userVO);
            }
        }

        return vo;
    }
}
