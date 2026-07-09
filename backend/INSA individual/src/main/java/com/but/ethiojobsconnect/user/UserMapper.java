package com.but.ethiojobsconnect.user;

import com.but.ethiojobsconnect.user.dto.UserResponse;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getPhone(),
                user.getLocation(),
                user.isVerified(),
                user.isApproved(),
                user.getCreatedAt()
        );
    }
}
