package com.but.ethiojobsconnect.job.dto;

import com.but.ethiojobsconnect.job.Currency;
import com.but.ethiojobsconnect.job.JobStatus;
import com.but.ethiojobsconnect.job.JobType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record JobResponse(
        Long id,
        String title,
        String description,
        String requirements,
        JobType type,
        String category,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        Currency currency,
        String location,
        LocalDate deadline,
        JobStatus status,
        boolean featured,
        Long companyId,
        String companyName,
        String companyLogoUrl,
        long applicationsCount,
        Instant createdAt
) {
}
