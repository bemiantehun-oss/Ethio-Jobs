package com.but.ethiojobsconnect.profile;

import com.but.ethiojobsconnect.user.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyProfileRepository extends JpaRepository<CompanyProfile, Long> {
    Optional<CompanyProfile> findByUser(User user);
}
