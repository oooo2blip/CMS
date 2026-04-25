package com.cms.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.blog.entity.ArticleTag;
import com.cms.blog.entity.Tag;
import com.cms.blog.exception.BusinessException;
import com.cms.blog.mapper.ArticleTagMapper;
import com.cms.blog.mapper.TagMapper;
import com.cms.blog.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private final ArticleTagMapper articleTagMapper;

    @Override
    public List<Tag> listAllActive() {
        return this.lambdaQuery()
                .eq(Tag::getStatus, 1)
                .orderByDesc(Tag::getCreatedAt)
                .list();
    }

    @Override
    public List<Tag> listByArticleId(Long articleId) {
        return baseMapper.selectByArticleId(articleId);
    }

    @Override
    public Tag getByDetails(Long id) {
        Tag tag = this.getById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        return tag;
    }

    @Override
    public boolean existsByName(String name, Long excludeId) {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getName, name);
        if (excludeId != null) {
            wrapper.ne(Tag::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveArticleTags(Long articleId, List<Long> tagIds) {
        articleTagMapper.deleteByArticleId(articleId);

        if (CollectionUtils.isEmpty(tagIds)) {
            return;
        }

        List<ArticleTag> articleTags = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Long tagId : tagIds) {
            ArticleTag articleTag = new ArticleTag();
            articleTag.setArticleId(articleId);
            articleTag.setTagId(tagId);
            articleTag.setCreatedAt(now);
            articleTags.add(articleTag);
        }

        articleTagMapper.batchInsert(articleTags);
    }

    @Override
    public void removeByArticleId(Long articleId) {
        articleTagMapper.deleteByArticleId(articleId);
    }
}
