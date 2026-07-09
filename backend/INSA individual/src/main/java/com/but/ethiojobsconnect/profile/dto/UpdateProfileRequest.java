package com.but.ethiojobsconnect.profile.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(max = 160) String companyName,
        @Size(max = 120) String industry,
        @Size(max = 4000) String description,
        @Size(max = 180) String website,
        @Size(max = 80) String size,
        @Size(max = 160) String headline,
        @Size(max = 4000) String bio,
        @Size(max = 4000) String skills,
        @Size(max = 4000) String experience,
        @Size(max = 4000) String education,
        @Size(max = 180) String portfolioUrl,
        @Size(max = 80) String location
) {
}
