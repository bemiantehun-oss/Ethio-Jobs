package com.but.ethiojobsconnect.interview;

import com.but.ethiojobsconnect.application.ApplicationService;
import com.but.ethiojobsconnect.application.ApplicationStatus;
import com.but.ethiojobsconnect.application.JobApplication;
import com.but.ethiojobsconnect.application.JobApplicationRepository;
import com.but.ethiojobsconnect.common.error.ApiException;
import com.but.ethiojobsconnect.interview.dto.InterviewRequest;
import com.but.ethiojobsconnect.interview.dto.InterviewResponse;
import com.but.ethiojobsconnect.mail.EmailService;
import com.but.ethiojobsconnect.notification.NotificationService;
import com.but.ethiojobsconnect.notification.NotificationType;
import com.but.ethiojobsconnect.profile.JobSeekerProfile;
import com.but.ethiojobsconnect.profile.JobSeekerProfileRepository;
import com.but.ethiojobsconnect.security.CurrentUserService;
import com.but.ethiojobsconnect.user.User;
import com.but.ethiojobsconnect.user.UserRole;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationService applicationService;
    private final JobApplicationRepository applicationRepository;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public InterviewService(
            InterviewRepository interviewRepository,
            ApplicationService applicationService,
            JobApplicationRepository applicationRepository,
            JobSeekerProfileRepository jobSeekerProfileRepository,
            CurrentUserService currentUserService,
            NotificationService notificationService,
            EmailService emailService
    ) {
        this.interviewRepository = interviewRepository;
        this.applicationService = applicationService;
        this.applicationRepository = applicationRepository;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.currentUserService = currentUserService;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @Transactional
    public InterviewResponse create(InterviewRequest request) {
        User user = currentUserService.getCurrentUser();
        JobApplication application = applicationService.find(request.applicationId());
        if (!application.getJob().getCompany().getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can schedule interviews only for your jobs");
        }
        Interview interview = new Interview();
        interview.setApplication(application);
        copy(request, interview);
        application.setStatus(ApplicationStatus.INTERVIEW);
        applicationRepository.save(application);
        Interview saved = interviewRepository.save(interview);
        User applicant = application.getApplicant().getUser();
        notificationService.create(applicant, "Interview scheduled", "Interview scheduled for " + application.getJob().getTitle(), NotificationType.INTERVIEW);
        emailService.sendInterviewEmail(applicant.getEmail(), applicant.getFullName(), application.getJob().getTitle(), saved.getScheduledAt().toString());
        return InterviewMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InterviewResponse> mine() {
        User user = currentUserService.getCurrentUser();
        List<JobApplication> applications;
        if (user.getRole() == UserRole.JOB_SEEKER) {
            JobSeekerProfile applicant = jobSeekerProfileRepository.findByUser(user)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Complete your profile first"));
            applications = applicationRepository.findByApplicantOrderByAppliedAtDesc(applicant);
        } else if (user.getRole() == UserRole.COMPANY) {
            applications = applicationRepository.findAll().stream()
                    .filter(application -> application.getJob().getCompany().getUser().getId().equals(user.getId()))
                    .toList();
        } else {
            applications = applicationRepository.findAll();
        }
        if (applications.isEmpty()) {
            return List.of();
        }
        return interviewRepository.findByApplicationInOrderByScheduledAtAsc(applications).stream()
                .map(InterviewMapper::toResponse)
                .toList();
    }

    @Transactional
    public InterviewResponse update(Long id, InterviewRequest request) {
        Interview interview = findOwned(id);
        copy(request, interview);
        return InterviewMapper.toResponse(interviewRepository.save(interview));
    }

    @Transactional
    public void delete(Long id) {
        interviewRepository.delete(findOwned(id));
    }

    private Interview findOwned(Long id) {
        User user = currentUserService.getCurrentUser();
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Interview not found"));
        if (!interview.getApplication().getJob().getCompany().getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can manage only your own interviews");
        }
        return interview;
    }

    private void copy(InterviewRequest request, Interview interview) {
        interview.setScheduledAt(request.scheduledAt());
        interview.setType(request.type());
        interview.setLocationOrLink(trim(request.locationOrLink()));
        interview.setNotes(trim(request.notes()));
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
