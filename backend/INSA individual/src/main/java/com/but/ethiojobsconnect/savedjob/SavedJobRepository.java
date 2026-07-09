package com.but.ethiojobsconnect.savedjob;

import com.but.ethiojobsconnect.job.Job;
import com.but.ethiojobsconnect.user.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    List<SavedJob> findByUserOrderBySavedAtDesc(User user);
    Optional<SavedJob> findByUserAndJob(User user, Job job);
    void deleteByUserAndJob(User user, Job job);
}
