package com.but.ethiojobsconnect.auth.dto;

import com.but.ethiojobsconnect.user.dto.UserResponse;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        long expiresInSeconds,
        UserResponse user
) {
}
