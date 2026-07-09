package com.but.ethiojobsconnect.profile;

import com.but.ethiojobsconnect.profile.dto.CompanyProfileResponse;
import com.but.ethiojobsconnect.profile.dto.ProfileResponse;
import com.but.ethiojobsconnect.profile.dto.UpdateProfileRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    public ProfileResponse me() {
        return profileService.me();
    }

    @PutMapping("/me")
    public ProfileResponse update(@Valid @RequestBody UpdateProfileRequest request) {
        return profileService.update(request);
    }

    @PostMapping(value = "/upload-cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('JOB_SEEKER','RECRUITER')")
    public ProfileResponse uploadCv(@RequestParam("file") MultipartFile file) {
        return profileService.uploadCv(file);
    }

    @PostMapping(value = "/upload-logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('COMPANY')")
    public ProfileResponse uploadLogo(@RequestParam("file") MultipartFile file) {
        return profileService.uploadLogo(file);
    }

    @GetMapping("/company/{id}")
    public CompanyProfileResponse company(@PathVariable Long id) {
        return profileService.company(id);
    }
}
