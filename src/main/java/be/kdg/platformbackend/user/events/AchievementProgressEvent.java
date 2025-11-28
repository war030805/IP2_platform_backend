package be.kdg.platformbackend.user.events;

import java.util.UUID;

public record AchievementProgressEvent(UUID playerId, UUID achievementId, int currentProgress) {
}
