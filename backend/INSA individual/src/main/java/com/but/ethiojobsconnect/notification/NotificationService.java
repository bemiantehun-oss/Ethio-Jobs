package com.but.ethiojobsconnect.notification;

import com.but.ethiojobsconnect.notification.dto.NotificationResponse;
import com.but.ethiojobsconnect.security.CurrentUserService;
import com.but.ethiojobsconnect.user.User;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CurrentUserService currentUserService;

    public NotificationService(NotificationRepository notificationRepository, CurrentUserService currentUserService) {
        this.notificationRepository = notificationRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public void create(User user, String title, String message, NotificationType type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> mine() {
        User user = currentUserService.getCurrentUserOrNull();
        if (user == null) {
            return List.of();
        }
        return notificationRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(NotificationMapper::toResponse)
                .toList();
    }

    @Transactional
    public void readAll() {
        List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(currentUserService.getCurrentUser());
        notifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(notifications);
    }
}
