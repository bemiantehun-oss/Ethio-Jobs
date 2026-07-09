package com.but.ethiojobsconnect.analytics;

import com.but.ethiojobsconnect.analytics.dto.MetricResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/applications-per-job")
    public List<MetricResponse> applicationsPerJob() {
        return analyticsService.applicationsPerJob();
    }

    @GetMapping("/hiring-funnel")
    public List<MetricResponse> hiringFunnel() {
        return analyticsService.hiringFunnel();
    }

    @GetMapping("/top-categories")
    public List<MetricResponse> topCategories() {
        return analyticsService.topCategories();
    }

    @GetMapping("/monthly-trend")
    public List<MetricResponse> monthlyTrend() {
        return analyticsService.monthlyTrend();
    }
}
