package com.but.ethiojobsconnect.auth.dto;

import com.but.ethiojobsconnect.user.dto.UserResponse;

public record RegisterResponse(
        String message,
        UserResponse user
) {
}
