package com.cms.blog.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cms.blog.common.PageResult;
import com.cms.blog.common.Result;
import com.cms.blog.entity.Category;
import com.cms.blog.exception.BusinessException;
import com.cms.blog.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public Result<PageResult<Category>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        Page<Category> page = new Page<>(current, size);
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Category::getName, keyword)
                    .or()
                    .like(Category::getDescription, keyword)
            );
        }
        if (status != null) {
            wrapper.eq(Category::getStatus, status);
        }
        wrapper.orderByAsc(Category::getSort)
                .orderByDesc(Category::getCreatedAt);

        Page<Category> result = categoryService.page(page, wrapper);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/list")
    public Result<List<Category>> listAll() {
        List<Category> categories = categoryService.list(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSort)
                        .orderByDesc(Category::getCreatedAt)
        );
        return Result.success(categories);
    }

    @GetMapping("/{id}")
    public Result<Category> getById(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return Result.success(category);
    }

    @PostMapping
    public Result<Category> create(@RequestBody Category category) {
        if (!StringUtils.hasText(category.getName())) {
            throw new BusinessException("分类名称不能为空");
        }
        if (categoryService.existsByName(category.getName(), null)) {
            throw new BusinessException("分类名称已存在");
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        categoryService.save(category);
        return Result.success("创建成功", category);
    }

    @PutMapping("/{id}")
    public Result<Category> update(@PathVariable Long id, @RequestBody Category category) {
        Category existing = categoryService.getById(id);
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }
        if (StringUtils.hasText(category.getName()) &&
                categoryService.existsByName(category.getName(), id)) {
            throw new BusinessException("分类名称已存在");
        }
        category.setId(id);
        categoryService.updateById(category);
        return Result.success("更新成功", categoryService.getById(id));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Category category = categoryService.getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        category.setStatus(status);
        categoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success();
    }
}
