package com.cms.blog.controller;

import com.cms.blog.common.Result;
import com.cms.blog.entity.Tag;
import com.cms.blog.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public Result<List<Tag>> list() {
        List<Tag> tags = tagService.listAllActive();
        return Result.success(tags);
    }

    @GetMapping("/{id}")
    public Result<Tag> getById(@PathVariable Long id) {
        Tag tag = tagService.getByDetails(id);
        return Result.success(tag);
    }
}
