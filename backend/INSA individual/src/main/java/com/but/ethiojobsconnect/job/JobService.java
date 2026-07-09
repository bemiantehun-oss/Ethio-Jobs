package com.but.ethiojobsconnect.job;

import com.but.ethiojobsconnect.application.JobApplicationRepository;
import com.but.ethiojobsconnect.application.dto.ApplicationResponse;
import com.but.ethiojobsconnect.application.ApplicationMapper;
import com.but.ethiojobsconnect.common.error.ApiException;
import com.but.ethiojobsconnect.job.dto.JobRequest;
import com.but.ethiojobsconnect.job.dto.JobResponse;
import com.but.ethiojobsconnect.job.dto.JobStatusRequest;
import com.but.ethiojobsconnect.profile.CompanyProfile;
import com.but.ethiojobsconnect.profile.CompanyProfileRepository;
import com.but.ethiojobsconnect.security.CurrentUserService;
import com.but.ethiojobsconnect.user.UserRepository;
import com.but.ethiojobsconnect.user.User;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final JobApplicationRepository applicationRepository;
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;

    public JobService(
            JobRepository jobRepository,
            CompanyProfileRepository companyProfileRepository,
            JobApplicationRepository applicationRepository,
            CurrentUserService currentUserService,
            UserRepository userRepository
    ) {
        this.jobRepository = jobRepository;
        this.companyProfileRepository = companyProfileRepository;
        this.applicationRepository = applicationRepository;
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> list() {
        return jobRepository.findAll(searchSpec(null, null, null, null, null, null)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobResponse get(Long id) {
        return toResponse(findJob(id));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> search(String q, String location, JobType type, String category, BigDecimal minSalary, BigDecimal maxSalary) {
        return jobRepository.findAll(searchSpec(q, location, type, category, minSalary, maxSalary)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public JobResponse create(JobRequest request) {
        User user = currentUserService.getCurrentUser();
        if (!user.isApproved()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Company account must be approved before posting jobs");
        }
        CompanyProfile company = companyProfileRepository.findByUser(user).orElse(null);
        if (company == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Complete your company profile before posting jobs");
        }
        Job job = new Job();
        copy(request, job);
        job.setCompany(company);
        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponse update(Long id, JobRequest request) {
        Job job = ownedJob(id);
        copy(request, job);
        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public void delete(Long id) {
        Job job = ownedJob(id);
        jobRepository.delete(job);
    }

    @Transactional
    public JobResponse updateStatus(Long id, JobStatusRequest request) {
        Job job = ownedJob(id);
        job.setStatus(request.status());
        return toResponse(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> applicationsForJob(Long id) {
        Job job = ownedJob(id);
        return applicationRepository.findByJobOrderByAppliedAtDesc(job).stream()
                .map(ApplicationMapper::toResponse)
                .toList();
    }

    public Job findJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
    }

    private Job ownedJob(Long id) {
        User user = currentUserService.getCurrentUser();
        Job job = findJob(id);
        if (!job.getCompany().getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can manage only your own jobs");
        }
        return job;
    }

    private JobResponse toResponse(Job job) {
        return JobMapper.toResponse(job, applicationRepository.countByJob(job));
    }

    private void copy(JobRequest request, Job job) {
        if (request.salaryMin() != null && request.salaryMax() != null
                && request.salaryMin().compareTo(request.salaryMax()) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Minimum salary cannot exceed maximum salary");
        }
        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setRequirements(request.requirements().trim());
        job.setType(request.type());
        job.setCategory(request.category().trim());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setCurrency(request.currency() == null ? Currency.ETB : request.currency());
        job.setLocation(request.location().trim());
        job.setDeadline(request.deadline());
        job.setStatus(request.status() == null ? JobStatus.OPEN : request.status());
        job.setFeatured(request.featured());
    }

    private Specification<Job> searchSpec(String q, String location, JobType type, String category, BigDecimal minSalary, BigDecimal maxSalary) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), JobStatus.OPEN));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("description")), like),
                        cb.like(cb.lower(root.get("requirements")), like)
                ));
            }
            if (location != null && !location.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("location")), location.trim().toLowerCase()));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }
            if (minSalary != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("salaryMax"), minSalary));
            }
            if (maxSalary != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("salaryMin"), maxSalary));
            }
            if (query != null) {
                query.orderBy(cb.desc(root.get("featured")), cb.desc(root.get("createdAt")));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
