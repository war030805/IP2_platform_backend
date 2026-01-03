package be.kdg.platformbackend.user.infrastructure.jpa;

import be.kdg.platformbackend.notification.infrastructure.jpa.JpaNotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<JpaUserEntity, UUID> {
    Optional<JpaUserEntity> findByEmail(String customerEmail);

    List<JpaUserEntity> findAllByLastSeenBefore(LocalDateTime threshold);

    @Query("""
                SELECT n
                FROM JpaUserEntity u
                JOIN u.notifications n
                WHERE u.id = :userId
            """)
    List<JpaNotificationEntity> findAllJpaNotificationsById(@Param("userId") UUID userId);
}
