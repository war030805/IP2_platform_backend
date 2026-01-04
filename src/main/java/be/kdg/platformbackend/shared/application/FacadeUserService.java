package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shared.api.dto.AchievementAcquiredDto;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Set;

public interface FacadeUserService {
    void updateOwnedGame(UserId fromString, GameId fromString1, int i);


    void addOwnedGames(UserId id, List<GameId> gameIds);
    void processAcquiredAchievement(AchievementAcquiredDto dto, Achievement achievement);
    void subtractPoints(UserId userId, int points);

    List<GameId> getOwnedGamesForUser(UserId userId);

    List<User> findUsersByIds(Set<UserId> members);

    User findById(UserId host);
}
