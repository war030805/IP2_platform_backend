package be.kdg.platformbackend.shared.api.dto;

import java.util.UUID;

public record AchievementAcquiredDto(UUID gameId, UUID playerId, String achievementName, String achievementDescription) {
}
