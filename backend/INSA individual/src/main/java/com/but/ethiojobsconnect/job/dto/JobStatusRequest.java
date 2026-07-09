package com.but.ethiojobsconnect.job.dto;

import com.but.ethiojobsconnect.job.JobStatus;
import jakarta.validation.constraints.NotNull;

public record JobStatusRequest(@NotNull JobStatus status) {
}
