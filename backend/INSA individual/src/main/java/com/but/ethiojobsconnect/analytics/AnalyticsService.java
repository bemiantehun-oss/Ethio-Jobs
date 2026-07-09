package com.but.ethiojobsconnect.analytics;

import com.but.ethiojobsconnect.analytics.dto.MetricResponse;
import com.but.ethiojobsconnect.application.JobApplicationRepository;
import com.but.ethiojobsconnect.job.JobRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    public AnalyticsService(JobApplicationRepository applicationRepository, JobRepository jobRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional(readOnly = true)
    public List<MetricResponse> applicationsPerJob() {
        return map(applicationRepository.countApplicationsPerJob());
    }

    @Transactional(readOnly = true)
    public List<MetricResponse> hiringFunnel() {
        return map(applicationRepository.countByStatus());
    }

    @Transactional(readOnly = true)
    public List<MetricResponse> topCategories() {
        return map(jobRepository.countByCategory());
    }

    @Transactional(readOnly = true)
    public List<MetricResponse> monthlyTrend() {
        return map(applicationRepository.monthlyTrend());
    }

    private List<MetricResponse> map(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new MetricResponse(String.valueOf(row[0]), ((Number) row[1]).longValue()))
                .toList();
    }
}
