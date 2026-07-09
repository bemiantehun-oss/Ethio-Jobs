package com.but.ethiojobsconnect.interview.dto;

import com.but.ethiojobsconnect.interview.InterviewType;
import java.time.Instant;
import java.time.LocalDateTime;

public record InterviewResponse(
        Long id,
        Long applicationId,
        String jobTitle,
        String applicantName,
        LocalDateTime scheduledAt,
        InterviewType type,
        String locationOrLink,
        String notes,
        Instant createdAt
) {
}
