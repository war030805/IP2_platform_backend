package be.kdg.platformbackend.user.infrastructure.jpa;

import be.kdg.platformbackend.notification.infrastructure.jpa.JpaNotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<JpaUserEntity, UUID> {
    Optional<JpaUserEntity> findByEmail(String customerEmail);

    List<JpaUserEntity> findAllByLastSeenBefore(LocalDateTime threshold);

    List<JpaNotificationEntity> findAllJpaNotificationsById(UUID userId);
}
