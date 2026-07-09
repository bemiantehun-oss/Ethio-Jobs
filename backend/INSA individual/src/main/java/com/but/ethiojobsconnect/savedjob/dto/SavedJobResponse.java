package com.but.ethiojobsconnect.savedjob.dto;

import com.but.ethiojobsconnect.job.dto.JobResponse;
import java.time.Instant;

public record SavedJobResponse(
        Long id,
        JobResponse job,
        Instant savedAt
) {
}
