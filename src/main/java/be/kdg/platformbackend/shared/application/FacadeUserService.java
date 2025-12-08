package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;

import java.util.List;
import java.util.Optional;

public interface FacadeUserService {
    void updateOwnedGame(UserId fromString, GameId fromString1, int i);

    User findById(UserId host);

    Optional<User> findByUserEmail(String customerEmail);

    UserAchievement getAllUserAchievementsByGameAndUser(AchievementId id, UserId userId);

    void addOwnedGames(UserId id, List<GameId> gameIds);
}
