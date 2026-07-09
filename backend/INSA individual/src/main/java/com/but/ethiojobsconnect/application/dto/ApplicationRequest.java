package com.but.ethiojobsconnect.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplicationRequest(
        @NotNull Long jobId,
        @Size(max = 6000) String coverLetter,
        @Size(max = 255) String cvUrl
) {
}
