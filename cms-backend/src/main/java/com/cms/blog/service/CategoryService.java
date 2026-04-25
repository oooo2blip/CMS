package com.cms.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.blog.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<Category> listAllActive();

    Category getByDetails(Long id);

    boolean existsByName(String name, Long excludeId);
}
