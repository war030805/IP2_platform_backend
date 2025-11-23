package be.kdg.platformbackend.achievement.domain.achievement;

import java.util.Optional;
import java.util.UUID;

public interface AchievementRepository {
    Optional<Achievement> findById(UUID id);
}
