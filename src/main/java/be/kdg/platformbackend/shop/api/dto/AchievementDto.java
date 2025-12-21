package be.kdg.platformbackend.shop.api.dto;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.AchievementType;

import java.util.UUID;

public record AchievementDto(
        UUID id,
        String name,
        String description,
        int points,
        int maxProgress,
        AchievementType type
) {
    public static AchievementDto fromDomain(Achievement achievement) {
        return new AchievementDto(
                achievement.getId().id(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getPoints(),
                achievement.getMaxProgress(),
                achievement.getAchievementType()
        );
    }
}
