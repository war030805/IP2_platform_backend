package be.kdg.platformbackend.shared.api.dto;

import be.kdg.platformbackend.shop.domain.game.AchievementType;

import java.util.UUID;

public record AchievementRegistrationEventDto(UUID id, UUID gameId, String name, String description, int points, int maxProgress, AchievementType type) {
}
