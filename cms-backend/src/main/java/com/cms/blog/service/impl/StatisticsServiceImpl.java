package com.cms.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cms.blog.entity.Article;
import com.cms.blog.entity.Category;
import com.cms.blog.entity.Comment;
import com.cms.blog.entity.User;
import com.cms.blog.entity.ViewRecord;
import com.cms.blog.mapper.ArticleMapper;
import com.cms.blog.mapper.CategoryMapper;
import com.cms.blog.mapper.CommentMapper;
import com.cms.blog.mapper.UserMapper;
import com.cms.blog.mapper.ViewRecordMapper;
import com.cms.blog.service.StatisticsService;
import com.cms.blog.vo.CategoryStatisticsVO;
import com.cms.blog.vo.DateStatisticsVO;
import com.cms.blog.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final ArticleMapper articleMapper;
    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final ViewRecordMapper viewRecordMapper;

    @Override
    public StatisticsVO getOverallStatistics() {
        StatisticsVO vo = new StatisticsVO();

        long totalArticles = articleMapper.selectCount(new LambdaQueryWrapper<Article>());
        vo.setTotalArticles(totalArticles);

        long publishedArticles = articleMapper.selectCount(
                new LambdaQueryWrapper<Article>().eq(Article::getStatus, 1)
        );
        vo.setPublishedArticles(publishedArticles);

        long draftArticles = articleMapper.selectCount(
                new LambdaQueryWrapper<Article>().eq(Article::getStatus, 0)
        );
        vo.setDraftArticles(draftArticles);

        long totalComments = commentMapper.selectCount(new LambdaQueryWrapper<Comment>());
        vo.setTotalComments(totalComments);

        long approvedComments = commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>().eq(Comment::getStatus, 1)
        );
        vo.setApprovedComments(approvedComments);

        long totalUsers = userMapper.selectCount(new LambdaQueryWrapper<User>());
        vo.setTotalUsers(totalUsers);

        List<Article> articles = articleMapper.selectList(new LambdaQueryWrapper<Article>()
                .select(Article::getViewCount));
        long totalViews = articles.stream()
                .mapToLong(Article::getViewCount)
                .sum();
        vo.setTotalViews(totalViews);

        LocalDate today = LocalDate.now();
        long todayViews = viewRecordMapper.selectCount(
                new LambdaQueryWrapper<ViewRecord>()
                        .eq(ViewRecord::getViewDate, today)
        );
        vo.setTodayViews(todayViews);

        return vo;
    }

    @Override
    public List<CategoryStatisticsVO> getCategoryStatistics() {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().eq(Category::getStatus, 1)
        );

        List<CategoryStatisticsVO> result = new ArrayList<>();

        for (Category category : categories) {
            long articleCount = articleMapper.selectCount(
                    new LambdaQueryWrapper<Article>()
                            .eq(Article::getCategoryId, category.getId())
                            .eq(Article::getStatus, 1)
            );

            CategoryStatisticsVO vo = new CategoryStatisticsVO();
            vo.setCategoryId(category.getId());
            vo.setCategoryName(category.getName());
            vo.setArticleCount(articleCount);

            result.add(vo);
        }

        return result;
    }

    @Override
    public List<DateStatisticsVO> getArticleTrend(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        List<Article> articles = articleMapper.selectList(
                new LambdaQueryWrapper<Article>()
                        .ge(Article::getCreatedAt, startDate)
                        .orderByAsc(Article::getCreatedAt)
        );

        Map<String, Long> countMap = articles.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getCreatedAt().format(formatter),
                        Collectors.counting()
                ));

        List<DateStatisticsVO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);
            Long count = countMap.getOrDefault(dateStr, 0L);

            DateStatisticsVO vo = new DateStatisticsVO();
            vo.setDate(dateStr);
            vo.setArticleCount(count);
            result.add(vo);
        }

        return result;
    }

    @Override
    public List<DateStatisticsVO> getViewTrend(int days) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        List<ViewRecord> records = viewRecordMapper.selectList(
                new LambdaQueryWrapper<ViewRecord>()
                        .ge(ViewRecord::getViewDate, startDate)
                        .orderByAsc(ViewRecord::getViewDate)
        );

        Map<String, Long> countMap = records.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getViewDate().format(formatter),
                        Collectors.counting()
                ));

        List<DateStatisticsVO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);
            Long count = countMap.getOrDefault(dateStr, 0L);

            DateStatisticsVO vo = new DateStatisticsVO();
            vo.setDate(dateStr);
            vo.setViewCount(count);
            result.add(vo);
        }

        return result;
    }
}
