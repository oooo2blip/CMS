package com.cms.blog.controller;

import com.cms.blog.common.Result;
import com.cms.blog.security.UserPrincipal;
import com.cms.blog.service.ArticleLikeService;
import com.cms.blog.vo.LikeToggleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @PostMapping("/status/batch")
    public Result<Map<Long, Boolean>> getLikeStatusBatch(@RequestBody List<Long> articleIds,
                                                            @AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null || articleIds == null || articleIds.isEmpty()) {
            Map<Long, Boolean> emptyResult = new HashMap<>();
            return Result.success(emptyResult);
        }
        Map<Long, Boolean> result = articleLikeService.checkLikeStatusBatch(principal.getId(), articleIds);
        return Result.success(result);
    }
}
