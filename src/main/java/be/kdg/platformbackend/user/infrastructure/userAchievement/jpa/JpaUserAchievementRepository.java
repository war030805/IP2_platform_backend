package be.kdg.platformbackend.user.infrastructure.userAchievement.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaUserAchievementRepository extends JpaRepository<JpaUserAchievementEntity, UUID> {
    @Query("""
                SELECT ua
                FROM JpaUserAchievementEntity ua
                JOIN JpaAchievementEntity a ON ua.id.achievementId = a.id
                WHERE a.game.id = :gameId AND ua.id.userId = :userId
            """)
    Optional<List<JpaUserAchievementEntity>> findAllByGameIdAndUserId(UUID gameId, UUID userId);

    @Query("""
                SELECT COUNT(ua)
                FROM JpaUserAchievementEntity ua
                JOIN JpaAchievementEntity a ON ua.id.achievementId = a.id
                WHERE ua.id.userId = :userId
                  AND a.game.id = :gameId
                  AND ua.unlockedAt IS NOT NULL
            """)
    int countByUserIdAndGameIdAndUnlockedAtIsNotNull(UUID userId, UUID gameId);
}
