package com.but.ethiojobsconnect.application;

import com.but.ethiojobsconnect.job.Job;
import com.but.ethiojobsconnect.profile.JobSeekerProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByApplicantOrderByAppliedAtDesc(JobSeekerProfile applicant);
    List<JobApplication> findByJobOrderByAppliedAtDesc(Job job);
    boolean existsByJobAndApplicant(Job job, JobSeekerProfile applicant);
    Optional<JobApplication> findByJobAndApplicant(Job job, JobSeekerProfile applicant);
    long countByJob(Job job);

    @Query("select a.job.title, count(a) from JobApplication a group by a.job.id, a.job.title order by count(a) desc")
    List<Object[]> countApplicationsPerJob();

    @Query("select a.status, count(a) from JobApplication a group by a.status")
    List<Object[]> countByStatus();

    @Query("select date_format(a.appliedAt, '%Y-%m'), count(a) from JobApplication a group by date_format(a.appliedAt, '%Y-%m') order by date_format(a.appliedAt, '%Y-%m')")
    List<Object[]> monthlyTrend();
}
