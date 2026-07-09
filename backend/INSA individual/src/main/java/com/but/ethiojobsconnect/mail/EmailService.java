package com.but.ethiojobsconnect.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;
    private final String frontendUrl;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.enabled}") boolean enabled,
            @Value("${app.mail.from}") String from,
            @Value("${app.frontend-url}") String frontendUrl
    ) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
        this.frontendUrl = frontendUrl;
    }

    public void sendVerificationEmail(String to, String fullName, String token) {
        String link = frontendUrl + "/verify-email?token=" + token;
        if (!enabled) {
            LOGGER.info("Email sending disabled. Verification token={}, To={}, Subject={}", token, to, "Verify your EthioJobs Connect account");
            return;
        }
        send(
                to,
                "Verify your EthioJobs Connect account",
                "Hello " + fullName + ",\n\n"
                        + "Welcome to EthioJobs Connect. Verify your email using this link:\n"
                        + link + "\n\n"
                        + "This link expires in 24 hours."
        );
    }

    public void sendPasswordResetEmail(String to, String fullName, String token) {
        String link = frontendUrl + "/reset-password?token=" + token;
        if (!enabled) {
            LOGGER.info("Email sending disabled. Password reset token={}, To={}, Subject={}", token, to, "Reset your EthioJobs Connect password");
            return;
        }
        send(
                to,
                "Reset your EthioJobs Connect password",
                "Hello " + fullName + ",\n\n"
                        + "Use this link to reset your password:\n"
                        + link + "\n\n"
                        + "This link expires in 30 minutes."
        );
    }

    public void sendApplicationStatusEmail(String to, String fullName, String jobTitle, String status) {
        send(
                to,
                "Application status updated",
                "Hello " + fullName + ",\n\n"
                        + "Your application for " + jobTitle + " is now: " + status + ".\n\n"
                        + "You can view the details in EthioJobs Connect."
        );
    }

    public void sendInterviewEmail(String to, String fullName, String jobTitle, String when) {
        send(
                to,
                "Interview scheduled",
                "Hello " + fullName + ",\n\n"
                        + "An interview has been scheduled for your " + jobTitle + " application at " + when + "."
        );
    }

    public void send(String to, String subject, String body) {
        if (!enabled) {
            LOGGER.info("Email sending disabled. To={}, Subject={}", to, subject);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (MailException exception) {
            LOGGER.error("Failed to send email to {}", to, exception);
        }
    }
}
