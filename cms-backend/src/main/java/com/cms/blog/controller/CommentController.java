package com.cms.blog.controller;

import com.cms.blog.common.Result;
import com.cms.blog.dto.CommentDTO;
import com.cms.blog.security.UserPrincipal;
import com.cms.blog.service.CommentService;
import com.cms.blog.vo.CommentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/article/{articleId}")
    public Result<List<CommentVO>> getByArticleId(@PathVariable Long articleId) {
        List<CommentVO> comments = commentService.getCommentsByArticleId(articleId);
        return Result.success(comments);
    }

    @PostMapping
    public Result<CommentVO> create(@Valid @RequestBody CommentDTO commentDTO,
                                      @AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            return Result.error(401, "请先登录");
        }
        CommentVO comment = commentService.createComment(commentDTO, principal.getId());
        return Result.success("评论成功", comment);
    }
}
