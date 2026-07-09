package com.but.ethiojobsconnect.auth;

import com.but.ethiojobsconnect.auth.dto.AuthResponse;
import com.but.ethiojobsconnect.auth.dto.ForgotPasswordRequest;
import com.but.ethiojobsconnect.auth.dto.LoginRequest;
import com.but.ethiojobsconnect.auth.dto.RefreshTokenRequest;
import com.but.ethiojobsconnect.auth.dto.RegisterRequest;
import com.but.ethiojobsconnect.auth.dto.RegisterResponse;
import com.but.ethiojobsconnect.auth.dto.ResetPasswordRequest;
import com.but.ethiojobsconnect.common.error.ApiException;
import com.but.ethiojobsconnect.mail.EmailService;
import com.but.ethiojobsconnect.security.JwtService;
import com.but.ethiojobsconnect.security.TokenHashUtil;
import com.but.ethiojobsconnect.user.User;
import com.but.ethiojobsconnect.user.UserMapper;
import com.but.ethiojobsconnect.user.UserRepository;
import com.but.ethiojobsconnect.user.UserRole;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long refreshExpirationMs;
    private final boolean mailEnabled;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            EmailService emailService,
            @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs,
            @Value("${app.mail.enabled:false}") boolean mailEnabled
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.emailService = emailService;
        this.refreshExpirationMs = refreshExpirationMs;
        this.mailEnabled = mailEnabled;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (request.role() == UserRole.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Admin accounts cannot be self-registered");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setPhone(normalizeOptional(request.phone()));
        user.setLocation(defaultLocation(request.location()));
        user.setVerified(mailEnabled ? false : true);
        user.setApproved(request.role() != UserRole.COMPANY);
        User savedUser = userRepository.save(user);

        if (mailEnabled) {
            EmailVerificationToken verificationToken = new EmailVerificationToken();
            verificationToken.setUser(savedUser);
            verificationToken.setToken(generateOpaqueToken());
            verificationToken.setExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS));
            emailVerificationTokenRepository.save(verificationToken);

            emailService.sendVerificationEmail(savedUser.getEmail(), savedUser.getFullName(), verificationToken.getToken());
        }

        String approvalMessage = savedUser.getRole() == UserRole.COMPANY
                ? " Company accounts also require admin approval before login."
                : "";
        return new RegisterResponse(
                mailEnabled ? "Registration successful. Please verify your email." + approvalMessage : "Registration successful.",
                UserMapper.toResponse(savedUser)
        );
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return issueTokenPair(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenHash = TokenHashUtil.sha256(request.refreshToken());
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

        if (refreshToken.isRevoked() || Instant.now().isAfter(refreshToken.getExpiresAt())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token has expired");
        }

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        return issueTokenPair(refreshToken.getUser());
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(normalizeEmail(request.email())).ifPresent(user -> {
            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setUser(user);
            resetToken.setToken(generateOpaqueToken());
            resetToken.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
            passwordResetTokenRepository.save(resetToken);
            emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), resetToken.getToken());
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Password reset token was not found"));

        if (resetToken.isUsed()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password reset token has already been used");
        }
        if (resetToken.isExpired()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password reset token has expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        resetToken.setUsedAt(Instant.now());
        userRepository.save(user);
        passwordResetTokenRepository.save(resetToken);
    }

    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken verificationToken = emailVerificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Verification token was not found"));
        if (verificationToken.isUsed()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Verification token has already been used");
        }
        if (verificationToken.isExpired()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Verification token has expired");
        }

        User user = verificationToken.getUser();
        user.setVerified(true);
        verificationToken.setUsedAt(Instant.now());
        userRepository.save(user);
        emailVerificationTokenRepository.save(verificationToken);
    }

    @Transactional(readOnly = true)
    public String getVerificationTokenForEmail(String email) {
        return emailVerificationTokenRepository.findTopByUserEmailOrderByCreatedAtDesc(normalizeEmail(email))
                .map(EmailVerificationToken::getToken)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Verification token was not found"));
    }

    private AuthResponse issueTokenPair(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenValue = generateOpaqueToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(TokenHashUtil.sha256(refreshTokenValue));
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpirationMs));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(
                accessToken,
                refreshTokenValue,
                jwtService.getAccessExpirationSeconds(),
                UserMapper.toResponse(user)
        );
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String defaultLocation(String location) {
        String normalized = normalizeOptional(location);
        return normalized == null ? "Addis Ababa" : normalized;
    }
}
