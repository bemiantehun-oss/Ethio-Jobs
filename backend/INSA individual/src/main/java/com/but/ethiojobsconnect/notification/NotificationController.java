package com.but.ethiojobsconnect.notification;

import com.but.ethiojobsconnect.common.dto.MessageResponse;
import com.but.ethiojobsconnect.notification.dto.NotificationResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> mine() {
        return notificationService.mine();
    }

    @PutMapping("/read-all")
    public MessageResponse readAll() {
        notificationService.readAll();
        return new MessageResponse("Notifications marked as read");
    }
}
