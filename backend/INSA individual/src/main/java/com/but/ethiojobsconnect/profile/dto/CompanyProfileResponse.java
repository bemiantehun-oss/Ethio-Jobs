package com.but.ethiojobsconnect.profile.dto;

import java.time.Instant;

public record CompanyProfileResponse(
        Long id,
        Long userId,
        String companyName,
        String industry,
        String description,
        String website,
        String logoUrl,
        String size,
        String location,
        Instant createdAt
) {
}
