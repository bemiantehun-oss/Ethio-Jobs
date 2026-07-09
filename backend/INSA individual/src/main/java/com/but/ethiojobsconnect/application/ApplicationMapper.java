package com.but.ethiojobsconnect.application;

import com.but.ethiojobsconnect.application.dto.ApplicationResponse;

public final class ApplicationMapper {

    private ApplicationMapper() {
    }

    public static ApplicationResponse toResponse(JobApplication application) {
        return new ApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompany().getId(),
                application.getJob().getCompany().getCompanyName(),
                application.getApplicant().getId(),
                application.getApplicant().getUser().getFullName(),
                application.getApplicant().getUser().getEmail(),
                application.getCoverLetter(),
                application.getCvUrl(),
                application.getStatus(),
                application.getAppliedAt(),
                application.getUpdatedAt()
        );
    }
}
