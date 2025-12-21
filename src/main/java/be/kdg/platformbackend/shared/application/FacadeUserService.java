package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FacadeUserService {
    void updateOwnedGame(UserId fromString, GameId fromString1, int i);

    Optional<User> findByIdOptional(UserId host);

    Optional<User> findByUserEmailOptional(String customerEmail);

    Optional<UserAchievement> getAllUserAchievementsByGameAndUserOptional(AchievementId id, UserId userId);

    Optional<User> addOwnedGames(UserId id, List<GameId> gameIds);

    Optional<User> makePurchaseGames(UserId userId, List<Achievement> achievements);
}
