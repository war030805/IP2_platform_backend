package be.kdg.platformbackend.shop.api.dto;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;

import java.util.UUID;

public record UserAchievementDto(
        UUID id,
        String name,
        String description,
        int maxProgress,
        int points,
        int currentProgress
) {
    public static UserAchievementDto fromDomain(Achievement achievement, UserAchievement userAchievement) {
        return new UserAchievementDto(
                achievement.getId().id(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getMaxProgress(),
                achievement.getPoints(),
                userAchievement.getCurrentProgress()
        );
    }
}
