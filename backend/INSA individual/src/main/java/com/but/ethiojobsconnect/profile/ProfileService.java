package com.but.ethiojobsconnect.profile;

import com.but.ethiojobsconnect.common.error.ApiException;
import com.but.ethiojobsconnect.profile.dto.CompanyProfileResponse;
import com.but.ethiojobsconnect.profile.dto.ProfileResponse;
import com.but.ethiojobsconnect.profile.dto.UpdateProfileRequest;
import com.but.ethiojobsconnect.security.CurrentUserService;
import com.but.ethiojobsconnect.storage.FileStorageService;
import com.but.ethiojobsconnect.user.User;
import com.but.ethiojobsconnect.user.UserMapper;
import com.but.ethiojobsconnect.user.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProfileService {

    private final CurrentUserService currentUserService;
    private final CompanyProfileRepository companyProfileRepository;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final FileStorageService fileStorageService;

    public ProfileService(
            CurrentUserService currentUserService,
            CompanyProfileRepository companyProfileRepository,
            JobSeekerProfileRepository jobSeekerProfileRepository,
            FileStorageService fileStorageService
    ) {
        this.currentUserService = currentUserService;
        this.companyProfileRepository = companyProfileRepository;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public ProfileResponse me() {
        User user = currentUserService.getCurrentUser();
        return new ProfileResponse(
                UserMapper.toResponse(user),
                companyProfileRepository.findByUser(user).map(ProfileMapper::toCompanyResponse).orElse(null),
                jobSeekerProfileRepository.findByUser(user).map(ProfileMapper::toJobSeekerResponse).orElse(null)
        );
    }

    @Transactional
    public ProfileResponse update(UpdateProfileRequest request) {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() == UserRole.COMPANY) {
            CompanyProfile profile = companyProfileRepository.findByUser(user).orElseGet(() -> {
                CompanyProfile created = new CompanyProfile();
                created.setUser(user);
                created.setCompanyName(user.getFullName());
                return created;
            });
            copyCompany(request, profile, user);
            companyProfileRepository.save(profile);
        } else if (user.getRole() == UserRole.JOB_SEEKER || user.getRole() == UserRole.RECRUITER) {
            JobSeekerProfile profile = jobSeekerProfileRepository.findByUser(user).orElseGet(() -> {
                JobSeekerProfile created = new JobSeekerProfile();
                created.setUser(user);
                return created;
            });
            copyJobSeeker(request, profile, user);
            jobSeekerProfileRepository.save(profile);
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Admin users do not have personal profiles");
        }
        return me();
    }

    @Transactional
    public ProfileResponse uploadCv(MultipartFile file) {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() != UserRole.JOB_SEEKER && user.getRole() != UserRole.RECRUITER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only job seekers and recruiters can upload CVs");
        }
        JobSeekerProfile profile = jobSeekerProfileRepository.findByUser(user).orElseGet(() -> {
            JobSeekerProfile created = new JobSeekerProfile();
            created.setUser(user);
            created.setLocation(user.getLocation());
            return created;
        });
        profile.setCvUrl(fileStorageService.storeCv(file));
        jobSeekerProfileRepository.save(profile);
        return me();
    }

    @Transactional
    public ProfileResponse uploadLogo(MultipartFile file) {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() != UserRole.COMPANY) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only companies can upload logos");
        }
        CompanyProfile profile = companyProfileRepository.findByUser(user).orElseGet(() -> {
            CompanyProfile created = new CompanyProfile();
            created.setUser(user);
            created.setCompanyName(user.getFullName());
            created.setLocation(user.getLocation());
            return created;
        });
        profile.setLogoUrl(fileStorageService.storeLogo(file));
        companyProfileRepository.save(profile);
        return me();
    }

    @Transactional(readOnly = true)
    public CompanyProfileResponse company(Long id) {
        CompanyProfile profile = companyProfileRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Company profile not found"));
        return ProfileMapper.toCompanyResponse(profile);
    }

    private void copyCompany(UpdateProfileRequest request, CompanyProfile profile, User user) {
        profile.setCompanyName(valueOrDefault(request.companyName(), profile.getCompanyName() == null ? user.getFullName() : profile.getCompanyName()));
        profile.setIndustry(trim(request.industry()));
        profile.setDescription(trim(request.description()));
        profile.setWebsite(trim(request.website()));
        profile.setSize(trim(request.size()));
        profile.setLocation(valueOrDefault(request.location(), user.getLocation()));
    }

    private void copyJobSeeker(UpdateProfileRequest request, JobSeekerProfile profile, User user) {
        profile.setHeadline(trim(request.headline()));
        profile.setBio(trim(request.bio()));
        profile.setSkills(trim(request.skills()));
        profile.setExperience(trim(request.experience()));
        profile.setEducation(trim(request.education()));
        profile.setPortfolioUrl(trim(request.portfolioUrl()));
        profile.setLocation(valueOrDefault(request.location(), user.getLocation()));
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String valueOrDefault(String value, String fallback) {
        String trimmed = trim(value);
        return trimmed == null ? fallback : trimmed;
    }
}
