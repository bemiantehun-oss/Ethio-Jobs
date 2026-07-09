package com.but.ethiojobsconnect.notification.dto;

import com.but.ethiojobsconnect.notification.NotificationType;
import java.time.Instant;

public record NotificationResponse(
        Long id,
        String title,
        String message,
        boolean read,
        NotificationType type,
        Instant createdAt
) {
}
