package com.but.ethiojobsconnect.savedjob;

import com.but.ethiojobsconnect.common.dto.MessageResponse;
import com.but.ethiojobsconnect.savedjob.dto.SavedJobResponse;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/saved-jobs")
public class SavedJobController {

    private final SavedJobService savedJobService;

    public SavedJobController(SavedJobService savedJobService) {
        this.savedJobService = savedJobService;
    }

    @PostMapping("/{jobId}")
    public SavedJobResponse save(@PathVariable Long jobId) {
        return savedJobService.save(jobId);
    }

    @DeleteMapping("/{jobId}")
    public MessageResponse delete(@PathVariable Long jobId) {
        savedJobService.delete(jobId);
        return new MessageResponse("Job removed from saved jobs");
    }

    @GetMapping
    public List<SavedJobResponse> mine() {
        return savedJobService.mine();
    }
}
