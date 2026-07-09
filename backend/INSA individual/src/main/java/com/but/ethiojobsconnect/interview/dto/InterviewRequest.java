package com.but.ethiojobsconnect.interview.dto;

import com.but.ethiojobsconnect.interview.InterviewType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record InterviewRequest(
        @NotNull Long applicationId,
        @NotNull @Future LocalDateTime scheduledAt,
        @NotNull InterviewType type,
        @Size(max = 255) String locationOrLink,
        @Size(max = 4000) String notes
) {
}
