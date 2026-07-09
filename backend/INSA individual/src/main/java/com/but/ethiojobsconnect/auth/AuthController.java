package com.but.ethiojobsconnect.auth;

import com.but.ethiojobsconnect.auth.dto.AuthResponse;
import com.but.ethiojobsconnect.auth.dto.ForgotPasswordRequest;
import com.but.ethiojobsconnect.auth.dto.LoginRequest;
import com.but.ethiojobsconnect.auth.dto.RefreshTokenRequest;
import com.but.ethiojobsconnect.auth.dto.RegisterRequest;
import com.but.ethiojobsconnect.auth.dto.RegisterResponse;
import com.but.ethiojobsconnect.auth.dto.ResetPasswordRequest;
import com.but.ethiojobsconnect.common.dto.MessageResponse;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh-token")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return new MessageResponse("If this email exists, password reset instructions have been sent");
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return new MessageResponse("Password has been reset successfully");
    }

    @GetMapping("/verify-email/{token}")
    public MessageResponse verifyEmail(@PathVariable String token) {
        authService.verifyEmail(token);
        return new MessageResponse("Email verified successfully");
    }

    @GetMapping("/verification-token/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> getVerificationToken(@PathVariable String email) {
        return Map.of("token", authService.getVerificationTokenForEmail(email));
    }
}
