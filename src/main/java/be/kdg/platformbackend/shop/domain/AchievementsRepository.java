package be.kdg.platformbackend.shop.domain;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;

import java.util.List;
import java.util.Optional;

public interface AchievementsRepository {

    List<Achievement> findAllByGameId(GameId id);
    Optional<Achievement> findAchievementByNameAndDescriptionOptional(String name, String description);

    Optional<Achievement> findByAchievementId(AchievementId achievementId);

    int countByGameId(GameId gameId);
}
