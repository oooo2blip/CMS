package com.cms.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.blog.entity.Tag;

import java.util.List;

public interface TagService extends IService<Tag> {

    List<Tag> listAllActive();

    List<Tag> listByArticleId(Long articleId);

    Tag getByDetails(Long id);

    boolean existsByName(String name, Long excludeId);

    void saveArticleTags(Long articleId, List<Long> tagIds);

    void removeByArticleId(Long articleId);
}
