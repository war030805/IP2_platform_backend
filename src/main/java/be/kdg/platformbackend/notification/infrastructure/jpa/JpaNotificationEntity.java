package be.kdg.platformbackend.notification.infrastructure.jpa;

import be.kdg.platformbackend.notification.domain.Notification;
import be.kdg.platformbackend.notification.domain.NotificationId;
import be.kdg.platformbackend.notification.domain.NotificationType;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="notifications")
public class JpaNotificationEntity {
    @Id
    @Getter
    private UUID id;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private LocalDateTime sentAt;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Column(nullable = false)
    private boolean isRead;

    public JpaNotificationEntity(UUID id, String message, LocalDateTime sentAt, NotificationType type, boolean isRead) {
        this.id = id;
        this.message = message;
        this.sentAt = sentAt;
        this.type = type;
        this.isRead = isRead;
    }

    public JpaNotificationEntity() {

    }

    public static JpaNotificationEntity fromDomain(Notification notification) {
        return new JpaNotificationEntity(
                notification.getNotificationId().id(),
                notification.getMessage(),
                notification.getSentAt(),
                notification.getType(),
                notification.isRead()
        );
    }

    public void updateFromDomain(Notification n) {
        this.message = n.getMessage();
        this.sentAt = n.getSentAt();
        this.isRead = n.isRead();
        this.type = n.getType();
    }

    public Notification toDomain() {
        return new Notification(
                new NotificationId(this.id),
                this.message,
                this.sentAt,
                this.type,
                this.isRead
        );
    }
}
