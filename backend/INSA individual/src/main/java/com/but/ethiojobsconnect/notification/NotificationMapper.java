package com.but.ethiojobsconnect.notification;

import com.but.ethiojobsconnect.notification.dto.NotificationResponse;

public final class NotificationMapper {

    private NotificationMapper() {
    }

    public static NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getType(),
                notification.getCreatedAt()
        );
    }
}
