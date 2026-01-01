package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;

public interface FacadeUserAchievementService {
    int getTotalAchievementsByUserAndGameId(UserId userId, GameId gameId);
}
