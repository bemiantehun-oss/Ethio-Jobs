package com.but.ethiojobsconnect.profile.dto;

public record JobSeekerProfileResponse(
        Long id,
        Long userId,
        String headline,
        String bio,
        String skills,
        String experience,
        String education,
        String cvUrl,
        String portfolioUrl,
        String location
) {
}
