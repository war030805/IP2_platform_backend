package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;

import java.util.Optional;

public interface FacadeAchievementService {
    Optional<Achievement> findAchievementByNameAndDescriptionOptional(String name, String description);

    int getTotalCount(GameId gameId);
}
