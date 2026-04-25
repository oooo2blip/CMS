package com.cms.blog.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cms.blog.common.PageResult;
import com.cms.blog.common.Result;
import com.cms.blog.dto.ArticleDTO;
import com.cms.blog.entity.Article;
import com.cms.blog.security.UserPrincipal;
import com.cms.blog.service.ArticleService;
import com.cms.blog.vo.ArticleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
public class AdminArticleController {

    private final ArticleService articleService;

    @GetMapping
    public Result<PageResult<ArticleVO>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {

        Page<Article> page = new Page<>(current, size);
        Page<ArticleVO> voPage = articleService.pageArticles(page, categoryId, status, keyword);
        return Result.success(PageResult.of(voPage));
    }

    @GetMapping("/{id}")
    public Result<ArticleVO> getById(@PathVariable Long id) {
        ArticleVO article = articleService.getArticleDetail(id);
        return Result.success(article);
    }

    @PostMapping
    public Result<ArticleVO> create(@Valid @RequestBody ArticleDTO articleDTO,
                                      @AuthenticationPrincipal UserPrincipal principal) {
        ArticleVO article = articleService.createArticle(articleDTO, principal.getId());
        return Result.success("创建成功", article);
    }

    @PutMapping("/{id}")
    public Result<ArticleVO> update(@PathVariable Long id,
                                      @Valid @RequestBody ArticleDTO articleDTO) {
        ArticleVO article = articleService.updateArticle(id, articleDTO);
        return Result.success("更新成功", article);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        articleService.updateArticleStatus(id, status);
        return Result.success();
    }

    @PutMapping("/{id}/toggle-top")
    public Result<Void> toggleTop(@PathVariable Long id) {
        articleService.toggleTop(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleService.removeById(id);
        return Result.success();
    }
}
