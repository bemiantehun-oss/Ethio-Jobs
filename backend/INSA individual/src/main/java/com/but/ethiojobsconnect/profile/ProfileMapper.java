package com.but.ethiojobsconnect.profile;

import com.but.ethiojobsconnect.profile.dto.CompanyProfileResponse;
import com.but.ethiojobsconnect.profile.dto.JobSeekerProfileResponse;

public final class ProfileMapper {

    private ProfileMapper() {
    }

    public static CompanyProfileResponse toCompanyResponse(CompanyProfile profile) {
        if (profile == null) {
            return null;
        }
        return new CompanyProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getCompanyName(),
                profile.getIndustry(),
                profile.getDescription(),
                profile.getWebsite(),
                profile.getLogoUrl(),
                profile.getSize(),
                profile.getLocation(),
                profile.getCreatedAt()
        );
    }

    public static JobSeekerProfileResponse toJobSeekerResponse(JobSeekerProfile profile) {
        if (profile == null) {
            return null;
        }
        return new JobSeekerProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getHeadline(),
                profile.getBio(),
                profile.getSkills(),
                profile.getExperience(),
                profile.getEducation(),
                profile.getCvUrl(),
                profile.getPortfolioUrl(),
                profile.getLocation()
        );
    }
}
