package be.kdg.platformbackend.notification.domain;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Notification {
    private NotificationId notificationId;
    private String message;
    private LocalDateTime sentAt = LocalDateTime.now();

    private NotificationType type;

    private boolean isRead = false;

    public Notification(NotificationId notificationId, String message, NotificationType type) {
        this.notificationId = notificationId;
        this.message = message;
        this.type = type;
    }

    public Notification(NotificationId notificationId, String message, LocalDateTime sentAt, NotificationType type, boolean isRead) {
        this.notificationId = notificationId;
        this.message = message;
        this.sentAt = sentAt;
        this.type = type;
        this.isRead = isRead;
    }

    public void read() {
        this.isRead=true;
    }
}
