package com.but.ethiojobsconnect.savedjob;

import com.but.ethiojobsconnect.common.error.ApiException;
import com.but.ethiojobsconnect.job.Job;
import com.but.ethiojobsconnect.job.JobMapper;
import com.but.ethiojobsconnect.job.JobRepository;
import com.but.ethiojobsconnect.application.JobApplicationRepository;
import com.but.ethiojobsconnect.savedjob.dto.SavedJobResponse;
import com.but.ethiojobsconnect.security.CurrentUserService;
import com.but.ethiojobsconnect.user.User;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final CurrentUserService currentUserService;

    public SavedJobService(
            SavedJobRepository savedJobRepository,
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository,
            CurrentUserService currentUserService
    ) {
        this.savedJobRepository = savedJobRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public SavedJobResponse save(Long jobId) {
        User user = currentUserService.getCurrentUser();
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        SavedJob savedJob = savedJobRepository.findByUserAndJob(user, job).orElseGet(() -> {
            SavedJob created = new SavedJob();
            created.setUser(user);
            created.setJob(job);
            return created;
        });
        return toResponse(savedJobRepository.save(savedJob));
    }

    @Transactional
    public void delete(Long jobId) {
        User user = currentUserService.getCurrentUser();
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        savedJobRepository.deleteByUserAndJob(user, job);
    }

    @Transactional(readOnly = true)
    public List<SavedJobResponse> mine() {
        User user = currentUserService.getCurrentUserOrNull();
        if (user == null) {
            return List.of();
        }
        return savedJobRepository.findByUserOrderBySavedAtDesc(user).stream()
                .map(this::toResponse)
                .toList();
    }

    private SavedJobResponse toResponse(SavedJob savedJob) {
        return new SavedJobResponse(
                savedJob.getId(),
                JobMapper.toResponse(savedJob.getJob(), applicationRepository.countByJob(savedJob.getJob())),
                savedJob.getSavedAt()
        );
    }
}
