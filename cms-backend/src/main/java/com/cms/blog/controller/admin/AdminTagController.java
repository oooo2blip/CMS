package com.cms.blog.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cms.blog.common.PageResult;
import com.cms.blog.common.Result;
import com.cms.blog.entity.Tag;
import com.cms.blog.exception.BusinessException;
import com.cms.blog.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tags")
@RequiredArgsConstructor
public class AdminTagController {

    private final TagService tagService;

    @GetMapping
    public Result<PageResult<Tag>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        Page<Tag> page = new Page<>(current, size);
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Tag::getName, keyword)
                    .or()
                    .like(Tag::getDescription, keyword)
            );
        }
        if (status != null) {
            wrapper.eq(Tag::getStatus, status);
        }
        wrapper.orderByDesc(Tag::getCreatedAt);

        Page<Tag> result = tagService.page(page, wrapper);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/list")
    public Result<List<Tag>> listAll() {
        List<Tag> tags = tagService.list(
                new LambdaQueryWrapper<Tag>()
                        .orderByDesc(Tag::getCreatedAt)
        );
        return Result.success(tags);
    }

    @GetMapping("/{id}")
    public Result<Tag> getById(@PathVariable Long id) {
        Tag tag = tagService.getById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        return Result.success(tag);
    }

    @PostMapping
    public Result<Tag> create(@RequestBody Tag tag) {
        if (!StringUtils.hasText(tag.getName())) {
            throw new BusinessException("标签名称不能为空");
        }
        if (tagService.existsByName(tag.getName(), null)) {
            throw new BusinessException("标签名称已存在");
        }
        if (tag.getColor() == null) {
            tag.setColor("#409EFF");
        }
        if (tag.getStatus() == null) {
            tag.setStatus(1);
        }
        tagService.save(tag);
        return Result.success("创建成功", tag);
    }

    @PutMapping("/{id}")
    public Result<Tag> update(@PathVariable Long id, @RequestBody Tag tag) {
        Tag existing = tagService.getById(id);
        if (existing == null) {
            throw new BusinessException("标签不存在");
        }
        if (StringUtils.hasText(tag.getName()) &&
                tagService.existsByName(tag.getName(), id)) {
            throw new BusinessException("标签名称已存在");
        }
        tag.setId(id);
        tagService.updateById(tag);
        return Result.success("更新成功", tagService.getById(id));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Tag tag = tagService.getById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        tag.setStatus(status);
        tagService.updateById(tag);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tagService.removeById(id);
        return Result.success();
    }
}
