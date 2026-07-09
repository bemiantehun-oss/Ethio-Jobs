package com.but.ethiojobsconnect.application;

import com.but.ethiojobsconnect.application.dto.ApplicationRequest;
import com.but.ethiojobsconnect.application.dto.ApplicationResponse;
import com.but.ethiojobsconnect.application.dto.ApplicationStatusRequest;
import com.but.ethiojobsconnect.common.error.ApiException;
import com.but.ethiojobsconnect.job.Job;
import com.but.ethiojobsconnect.job.JobRepository;
import com.but.ethiojobsconnect.job.JobStatus;
import com.but.ethiojobsconnect.mail.EmailService;
import com.but.ethiojobsconnect.notification.NotificationService;
import com.but.ethiojobsconnect.notification.NotificationType;
import com.but.ethiojobsconnect.profile.JobSeekerProfile;
import com.but.ethiojobsconnect.profile.JobSeekerProfileRepository;
import com.but.ethiojobsconnect.security.CurrentUserService;
import com.but.ethiojobsconnect.user.User;
import com.but.ethiojobsconnect.user.UserRole;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> TRANSITIONS = new EnumMap<>(ApplicationStatus.class);

    static {
        TRANSITIONS.put(ApplicationStatus.APPLIED, Set.of(ApplicationStatus.REVIEWING, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.REVIEWING, Set.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.SHORTLISTED, Set.of(ApplicationStatus.INTERVIEW, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.INTERVIEW, Set.of(ApplicationStatus.OFFERED, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.OFFERED, Set.of(ApplicationStatus.HIRED, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.HIRED, Set.of());
        TRANSITIONS.put(ApplicationStatus.REJECTED, Set.of());
    }

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public ApplicationService(
            JobApplicationRepository applicationRepository,
            JobRepository jobRepository,
            JobSeekerProfileRepository jobSeekerProfileRepository,
            CurrentUserService currentUserService,
            NotificationService notificationService,
            EmailService emailService
    ) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.currentUserService = currentUserService;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @Transactional
    public ApplicationResponse apply(ApplicationRequest request) {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() != UserRole.JOB_SEEKER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only job seekers can apply for jobs");
        }
        Job job = jobRepository.findById(request.jobId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        if (job.getStatus() != JobStatus.OPEN || job.getDeadline().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This job is not open for applications");
        }
        JobSeekerProfile applicant = jobSeekerProfileRepository.findByUser(user)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Complete your profile before applying"));
        if (applicationRepository.existsByJobAndApplicant(job, applicant)) {
            throw new ApiException(HttpStatus.CONFLICT, "You already applied for this job");
        }
        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicant(applicant);
        application.setCoverLetter(trim(request.coverLetter()));
        application.setCvUrl(request.cvUrl() == null || request.cvUrl().isBlank() ? applicant.getCvUrl() : request.cvUrl().trim());
        application.setStatus(ApplicationStatus.APPLIED);
        return ApplicationMapper.toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> mine() {
        User user = currentUserService.getCurrentUserOrNull();
        if (user == null) {
            return List.of();
        }
        JobSeekerProfile applicant = jobSeekerProfileRepository.findByUser(user)
            .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Complete your profile first"));
        return applicationRepository.findByApplicantOrderByAppliedAtDesc(applicant).stream()
            .map(ApplicationMapper::toResponse)
            .toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(Long id, ApplicationStatusRequest request) {
        User user = currentUserService.getCurrentUser();
        JobApplication application = find(id);
        if (!application.getJob().getCompany().getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can update only applications for your jobs");
        }
        if (!TRANSITIONS.get(application.getStatus()).contains(request.status())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid application status transition");
        }
        application.setStatus(request.status());
        JobApplication saved = applicationRepository.save(application);
        User applicantUser = saved.getApplicant().getUser();
        notificationService.create(
                applicantUser,
                "Application status updated",
                "Your application for " + saved.getJob().getTitle() + " is now " + saved.getStatus(),
                NotificationType.APPLICATION_STATUS
        );
        emailService.sendApplicationStatusEmail(
                applicantUser.getEmail(),
                applicantUser.getFullName(),
                saved.getJob().getTitle(),
                saved.getStatus().name()
        );
        return ApplicationMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        User user = currentUserService.getCurrentUser();
        JobApplication application = find(id);
        boolean applicantOwns = application.getApplicant().getUser().getId().equals(user.getId());
        boolean companyOwns = application.getJob().getCompany().getUser().getId().equals(user.getId());
        if (!applicantOwns && !companyOwns) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot delete this application");
        }
        applicationRepository.delete(application);
    }

    public JobApplication find(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
