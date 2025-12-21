package be.kdg.platformbackend.user.api.dto;

import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserAchievementDto(
        UUID id,
        int currentProgress,
        LocalDateTime unlockedAt
) {
    public static UserAchievementDto fromDomain(UserAchievement ua) {
        return new UserAchievementDto(
                ua.getAchievementId().id(),
                ua.getCurrentProgress(),
                ua.getUnlockedAt()
        );
    }
}
