package com.but.ethiojobsconnect.job;

import com.but.ethiojobsconnect.common.dto.MessageResponse;
import com.but.ethiojobsconnect.application.dto.ApplicationResponse;
import com.but.ethiojobsconnect.job.dto.JobRequest;
import com.but.ethiojobsconnect.job.dto.JobResponse;
import com.but.ethiojobsconnect.job.dto.JobStatusRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public List<JobResponse> list() {
        return jobService.list();
    }

    @GetMapping("/{id}")
    public JobResponse get(@PathVariable Long id) {
        return jobService.get(id);
    }

    @GetMapping("/search")
    public List<JobResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) JobType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary) {
        return jobService.search(q, location, type, category, minSalary, maxSalary);
    }

    @PostMapping
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<JobResponse> create(@Valid @RequestBody JobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return jobService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public MessageResponse delete(@PathVariable Long id) {
        jobService.delete(id);
        return new MessageResponse("Job deleted");
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('COMPANY')")
    public JobResponse status(@PathVariable Long id, @Valid @RequestBody JobStatusRequest request) {
        return jobService.updateStatus(id, request);
    }

    @GetMapping("/{id}/applications")
    @PreAuthorize("hasRole('COMPANY')")
    public List<ApplicationResponse> applications(@PathVariable Long id) {
        return jobService.applicationsForJob(id);
    }
}
