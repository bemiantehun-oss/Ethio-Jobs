package com.but.ethiojobsconnect.application.dto;

import com.but.ethiojobsconnect.application.ApplicationStatus;
import java.time.Instant;

public record ApplicationResponse(
        Long id,
        Long jobId,
        String jobTitle,
        Long companyId,
        String companyName,
        Long applicantId,
        String applicantName,
        String applicantEmail,
        String coverLetter,
        String cvUrl,
        ApplicationStatus status,
        Instant appliedAt,
        Instant updatedAt
) {
}
