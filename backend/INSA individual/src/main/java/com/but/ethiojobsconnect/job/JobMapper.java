package com.but.ethiojobsconnect.job;

import com.but.ethiojobsconnect.job.dto.JobResponse;

public final class JobMapper {

    private JobMapper() {
    }

    public static JobResponse toResponse(Job job, long applicationsCount) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getRequirements(),
                job.getType(),
                job.getCategory(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getCurrency(),
                job.getLocation(),
                job.getDeadline(),
                job.getStatus(),
                job.isFeatured(),
                job.getCompany().getId(),
                job.getCompany().getCompanyName(),
                job.getCompany().getLogoUrl(),
                applicationsCount,
                job.getCreatedAt()
        );
    }
}
