package com.but.ethiojobsconnect.config;

import com.but.ethiojobsconnect.user.User;
import com.but.ethiojobsconnect.user.UserRepository;
import com.but.ethiojobsconnect.user.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminFullName;

    public AdminBootstrap(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword,
            @Value("${app.admin.full-name}") String adminFullName
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminFullName = adminFullName;
    }

    @Override
    public void run(String... args) {
        try {
            String email = adminEmail.trim().toLowerCase();
            userRepository.findByEmail(email).ifPresentOrElse(existingAdmin -> {
                if (existingAdmin.getRole() == UserRole.ADMIN && (!existingAdmin.isVerified() || !existingAdmin.isApproved())) {
                    existingAdmin.setVerified(true);
                    existingAdmin.setApproved(true);
                    userRepository.save(existingAdmin);
                }
            }, () -> {
                User admin = new User();
                admin.setFullName(adminFullName);
                admin.setEmail(email);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRole(UserRole.ADMIN);
                admin.setLocation("Addis Ababa");
                admin.setVerified(true);
                admin.setApproved(true);
                userRepository.save(admin);
            });
        } catch (Exception e) {
            System.err.println("Warning: Could not create admin user. Please ensure database schema is correct.");
            e.printStackTrace();
        }
    }
}
