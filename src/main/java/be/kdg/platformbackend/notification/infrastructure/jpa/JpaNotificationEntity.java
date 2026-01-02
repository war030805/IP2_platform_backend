package be.kdg.platformbackend.notification.infrastructure.jpa;

import be.kdg.platformbackend.notification.domain.Notification;
import be.kdg.platformbackend.notification.domain.NotificationId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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

    public JpaNotificationEntity(UUID id, String message, LocalDateTime sentAt) {
        this.id = id;
        this.message = message;
        this.sentAt = sentAt;
    }

    public JpaNotificationEntity() {

    }

    public static JpaNotificationEntity fromDomain(Notification notification) {
        return new JpaNotificationEntity(
                notification.getNotificationId().id(),
                notification.getMessage(),
                notification.getSentAt()
        );
    }

    public Notification toDomain() {
        return new Notification(
                new NotificationId(this.id),
                this.message,
                this.sentAt
        );
    }
}
