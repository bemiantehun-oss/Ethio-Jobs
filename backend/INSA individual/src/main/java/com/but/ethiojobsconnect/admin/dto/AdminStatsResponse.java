package com.but.ethiojobsconnect.admin.dto;

public record AdminStatsResponse(
        long users,
        long companies,
        long jobSeekers,
        long recruiters,
        long jobs,
        long applications
) {
}
