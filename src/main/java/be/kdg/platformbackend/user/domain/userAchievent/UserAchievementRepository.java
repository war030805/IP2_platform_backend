package be.kdg.platformbackend.user.domain.userAchievent;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Optional;

public interface UserAchievementRepository {

    Optional<UserAchievement> findAllUserAchievementsByAchievementAndUser(AchievementId achievementId, UserId userId);
}
