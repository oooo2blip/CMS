package com.cms.blog.controller;

import com.cms.blog.common.Result;
import com.cms.blog.security.UserPrincipal;
import com.cms.blog.service.ArticleLikeService;
import com.cms.blog.vo.LikeToggleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/likes")
@RequiredArgsConstructor
public class LikeController {

    private final ArticleLikeService articleLikeService;

    @PostMapping("/toggle/{articleId}")
    public Result<LikeToggleVO> toggleLike(@PathVariable Long articleId,
                                             @AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            return Result.error(401, "请先登录");
        }
        LikeToggleVO result = articleLikeService.toggleLike(articleId, principal.getId());
        return Result.success(result);
    }

    @GetMapping("/status/{articleId}")
    public Result<Boolean> getLikeStatus(@PathVariable Long articleId,
                                           @AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            return Result.success(false);
        }
        boolean liked = articleLikeService.checkLikeStatus(articleId, principal.getId());
        return Result.success(liked);
    }
}
