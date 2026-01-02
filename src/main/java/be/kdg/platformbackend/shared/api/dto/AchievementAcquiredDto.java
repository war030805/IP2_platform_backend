package be.kdg.platformbackend.shared.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementAcquiredDto(UUID achievementId, UUID gameId, UUID playerId, String achievementName, String achievementDescription, LocalDateTime unlockedAt) {
}
