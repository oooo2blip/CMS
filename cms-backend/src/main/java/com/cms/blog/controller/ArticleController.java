package com.cms.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cms.blog.common.PageResult;
import com.cms.blog.common.Result;
import com.cms.blog.entity.Article;
import com.cms.blog.service.ArticleService;
import com.cms.blog.vo.ArticleVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public Result<PageResult<ArticleVO>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) String keyword) {

        Page<Article> page = new Page<>(current, size);
        Page<ArticleVO> voPage = articleService.pagePublishedArticles(page, categoryId, tagId, keyword);
        return Result.success(PageResult.of(voPage));
    }

    @GetMapping("/{id}")
    public Result<ArticleVO> getById(@PathVariable Long id, HttpServletRequest request) {
        String ip = getClientIp(request);
        ArticleVO article = articleService.getPublishedArticle(id, ip);
        return Result.success(article);
    }

    @GetMapping("/recent")
    public Result<List<ArticleVO>> getRecent(@RequestParam(defaultValue = "10") Integer limit) {
        List<ArticleVO> articles = articleService.getRecentArticles(limit);
        return Result.success(articles);
    }

    @GetMapping("/hot")
    public Result<List<ArticleVO>> getHot(@RequestParam(defaultValue = "10") Integer limit) {
        List<ArticleVO> articles = articleService.getHotArticles(limit);
        return Result.success(articles);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
