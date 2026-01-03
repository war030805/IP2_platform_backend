package be.kdg.platformbackend.user.api.dto;

import be.kdg.platformbackend.notification.domain.Notification;
import be.kdg.platformbackend.notification.domain.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDto (UUID notificationId, String message, LocalDateTime sentAt, NotificationType type, boolean isRead) {
    public static NotificationDto from (Notification notification){
        return new NotificationDto(notification.getNotificationId().id(),notification.getMessage(),notification.getSentAt(),notification.getType(), notification.isRead());
    }
}
