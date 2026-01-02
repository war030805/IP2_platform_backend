package be.kdg.platformbackend.user.api.dto;

import be.kdg.platformbackend.notification.domain.Notification;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDto (UUID notificationId, String message, LocalDateTime sentAt){
    public static NotificationDto from (Notification notification){
        return new NotificationDto(notification.getNotificationId().id(),notification.getMessage(),notification.getSentAt());
    }
}
