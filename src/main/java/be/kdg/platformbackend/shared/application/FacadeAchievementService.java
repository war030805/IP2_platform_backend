package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;

import java.util.Optional;

public interface FacadeAchievementService {
    Optional<Achievement> findAchievementByNameAndDescriptionOptional(String name, String description);

    Optional<Achievement> findOptionalAchievementById(AchievementId achievementId);

    int getTotalCount(GameId gameId);
}
