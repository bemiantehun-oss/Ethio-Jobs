package com.but.ethiojobsconnect.admin;

import com.but.ethiojobsconnect.admin.dto.AdminStatsResponse;
import com.but.ethiojobsconnect.application.JobApplicationRepository;
import com.but.ethiojobsconnect.common.error.ApiException;
import com.but.ethiojobsconnect.job.JobRepository;
import com.but.ethiojobsconnect.security.CurrentUserService;
import com.but.ethiojobsconnect.user.User;
import com.but.ethiojobsconnect.user.UserMapper;
import com.but.ethiojobsconnect.user.UserRepository;
import com.but.ethiojobsconnect.user.UserRole;
import com.but.ethiojobsconnect.user.dto.UserResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final CurrentUserService currentUserService;

    public AdminService(
            UserRepository userRepository,
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository,
            CurrentUserService currentUserService
    ) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> users() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse approve(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        user.setApproved(true);
        return UserMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        User current = currentUserService.getCurrentUser();
        if (current.getId().equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot delete your own account");
        }
        if (!userRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
        }
        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        List<User> users = userRepository.findAll();
        return new AdminStatsResponse(
                users.size(),
                users.stream().filter(user -> user.getRole() == UserRole.COMPANY).count(),
                users.stream().filter(user -> user.getRole() == UserRole.JOB_SEEKER).count(),
                users.stream().filter(user -> user.getRole() == UserRole.RECRUITER).count(),
                jobRepository.count(),
                applicationRepository.count()
        );
    }
}
