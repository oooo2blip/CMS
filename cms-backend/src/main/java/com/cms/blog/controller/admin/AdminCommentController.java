package com.cms.blog.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cms.blog.common.PageResult;
import com.cms.blog.common.Result;
import com.cms.blog.entity.Comment;
import com.cms.blog.service.CommentService;
import com.cms.blog.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;

    @GetMapping
    public Result<PageResult<CommentVO>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long articleId,
            @RequestParam(required = false) Integer status) {

        Page<Comment> page = new Page<>(current, size);
        Page<Comment> commentPage = commentService.pageComments(page, articleId, status);

        List<CommentVO> vos = commentPage.getRecords().stream()
                .map(commentService::toCommentVO)
                .collect(Collectors.toList());

        return Result.success(PageResult.of(vos, commentPage.getTotal(), commentPage.getSize(), commentPage.getCurrent()));
    }

    @GetMapping("/{id}")
    public Result<CommentVO> getById(@PathVariable Long id) {
        Comment comment = commentService.getById(id);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        return Result.success(commentService.toCommentVO(comment));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        commentService.updateCommentStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success();
    }
}
