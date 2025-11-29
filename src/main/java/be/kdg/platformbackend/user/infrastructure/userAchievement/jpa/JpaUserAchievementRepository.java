package be.kdg.platformbackend.user.infrastructure.userAchievement.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface JpaUserAchievementRepository extends JpaRepository<JpaUserAchievementEntity, UUID> {

    @Query("""
            SELECT ua
            FROM JpaUserAchievementEntity ua
            WHERE ua.id.achievementId= :achievementId and ua.id.userId= :userId
            """)
    Optional<JpaUserAchievementEntity> findAllUserAchievementsByAchievementAndUser(UUID userId, UUID achievementId);
}
