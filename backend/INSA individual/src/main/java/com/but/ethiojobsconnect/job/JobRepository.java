package com.but.ethiojobsconnect.job;

import com.but.ethiojobsconnect.profile.CompanyProfile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    List<Job> findByCompanyOrderByCreatedAtDesc(CompanyProfile company);

    long countByCompany(CompanyProfile company);

    @Query("select j.category, count(j) from Job j group by j.category order by count(j) desc")
    List<Object[]> countByCategory();
}
