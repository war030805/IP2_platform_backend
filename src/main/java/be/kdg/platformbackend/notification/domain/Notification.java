package be.kdg.platformbackend.notification.domain;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Notification {
    private NotificationId notificationId;
    private String message;
    private LocalDateTime sentAt = LocalDateTime.now();

    public Notification(NotificationId notificationId, String message) {
        this.notificationId = notificationId;
        this.message = message;
    }

    public Notification(NotificationId notificationId, String message, LocalDateTime sentAt) {
        this.notificationId = notificationId;
        this.message = message;
        this.sentAt = sentAt;
    }
}
