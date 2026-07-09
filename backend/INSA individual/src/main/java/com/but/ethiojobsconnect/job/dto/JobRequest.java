package com.but.ethiojobsconnect.job.dto;

import com.but.ethiojobsconnect.job.Currency;
import com.but.ethiojobsconnect.job.JobStatus;
import com.but.ethiojobsconnect.job.JobType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record JobRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 12000) String description,
        @NotBlank @Size(max = 12000) String requirements,
        @NotNull JobType type,
        @NotBlank @Size(max = 100) String category,
        @DecimalMin("0.0") BigDecimal salaryMin,
        @DecimalMin("0.0") BigDecimal salaryMax,
        Currency currency,
        @NotBlank @Size(max = 80) String location,
        @NotNull @Future LocalDate deadline,
        JobStatus status,
        boolean featured
) {
}
