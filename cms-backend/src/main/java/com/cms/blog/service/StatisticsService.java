package com.cms.blog.service;

import com.cms.blog.vo.CategoryStatisticsVO;
import com.cms.blog.vo.DateStatisticsVO;
import com.cms.blog.vo.StatisticsVO;

import java.util.List;

public interface StatisticsService {

    StatisticsVO getOverallStatistics();

    List<CategoryStatisticsVO> getCategoryStatistics();

    List<DateStatisticsVO> getArticleTrend(int days);

    List<DateStatisticsVO> getViewTrend(int days);
}
