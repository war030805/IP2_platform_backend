package be.kdg.platformbackend.user.domain.userAchievent;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Optional;

public interface UserAchievementRepository {

    Optional<List<UserAchievement>> findAllUserAchievementsByGameAndUser(GameId gameId, UserId userId);

    int countAllByUserIdAndGameId(UserId userId, GameId gameId);
}
