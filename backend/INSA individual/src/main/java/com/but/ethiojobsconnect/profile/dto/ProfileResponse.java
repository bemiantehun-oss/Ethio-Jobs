package com.but.ethiojobsconnect.profile.dto;

import com.but.ethiojobsconnect.user.dto.UserResponse;

public record ProfileResponse(
        UserResponse user,
        CompanyProfileResponse companyProfile,
        JobSeekerProfileResponse jobSeekerProfile
) {
}
