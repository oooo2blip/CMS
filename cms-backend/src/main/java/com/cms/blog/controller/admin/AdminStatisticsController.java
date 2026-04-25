package com.cms.blog.controller.admin;

import com.cms.blog.common.Result;
import com.cms.blog.service.StatisticsService;
import com.cms.blog.vo.CategoryStatisticsVO;
import com.cms.blog.vo.DateStatisticsVO;
import com.cms.blog.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/statistics")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    public Result<StatisticsVO> getOverview() {
        StatisticsVO statistics = statisticsService.getOverallStatistics();
        return Result.success(statistics);
    }

    @GetMapping("/category")
    public Result<List<CategoryStatisticsVO>> getCategoryStatistics() {
        List<CategoryStatisticsVO> statistics = statisticsService.getCategoryStatistics();
        return Result.success(statistics);
    }

    @GetMapping("/article-trend")
    public Result<List<DateStatisticsVO>> getArticleTrend(
            @RequestParam(defaultValue = "7") int days) {
        List<DateStatisticsVO> trend = statisticsService.getArticleTrend(days);
        return Result.success(trend);
    }

    @GetMapping("/view-trend")
    public Result<List<DateStatisticsVO>> getViewTrend(
            @RequestParam(defaultValue = "7") int days) {
        List<DateStatisticsVO> trend = statisticsService.getViewTrend(days);
        return Result.success(trend);
    }
}
