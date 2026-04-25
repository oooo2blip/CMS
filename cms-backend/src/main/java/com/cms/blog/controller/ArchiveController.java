package com.cms.blog.controller;

import com.cms.blog.common.Result;
import com.cms.blog.service.ArticleService;
import com.cms.blog.vo.ArchiveVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/archives")
@RequiredArgsConstructor
public class ArchiveController {

    private final ArticleService articleService;

    @GetMapping
    public Result<List<ArchiveVO>> getArchives() {
        List<ArchiveVO> archives = articleService.getArchives();
        return Result.success(archives);
    }
}
