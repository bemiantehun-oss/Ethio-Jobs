package com.but.ethiojobsconnect.user.dto;

import com.but.ethiojobsconnect.user.UserRole;
import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        UserRole role,
        String phone,
        String location,
        boolean verified,
        boolean approved,
        Instant createdAt
) {
}
