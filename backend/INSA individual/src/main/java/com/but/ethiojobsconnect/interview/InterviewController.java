package com.but.ethiojobsconnect.interview;

import com.but.ethiojobsconnect.common.dto.MessageResponse;
import com.but.ethiojobsconnect.interview.dto.InterviewRequest;
import com.but.ethiojobsconnect.interview.dto.InterviewResponse;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<InterviewResponse> create(@Valid @RequestBody InterviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.create(request));
    }

    @GetMapping("/my")
    public List<InterviewResponse> mine() {
        return interviewService.mine();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public InterviewResponse update(@PathVariable Long id, @Valid @RequestBody InterviewRequest request) {
        return interviewService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public MessageResponse delete(@PathVariable Long id) {
        interviewService.delete(id);
        return new MessageResponse("Interview deleted");
    }
}
