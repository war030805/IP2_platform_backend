package be.kdg.platformbackend.user.infrastructure;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievementRepository;
import be.kdg.platformbackend.user.infrastructure.userAchievement.jpa.JpaUserAchievementEntity;
import be.kdg.platformbackend.user.infrastructure.userAchievement.jpa.JpaUserAchievementRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbUserAchievementRepository implements UserAchievementRepository {
    private final JpaUserAchievementRepository jpaUserAchievementRepository;

    public DbUserAchievementRepository(JpaUserAchievementRepository jpaUserAchievementRepository) {
        this.jpaUserAchievementRepository = jpaUserAchievementRepository;
    }

    @Override
    public Optional<List<UserAchievement>> findAllUserAchievementsByGameAndUser(GameId gameId, UserId userId) {
        return jpaUserAchievementRepository.findAllByGameIdAndUserId(gameId.id(), userId.id())
                .map(jpaEntities -> jpaEntities.stream()
                        .map(JpaUserAchievementEntity::toDomain)
                        .toList());
    }

    @Override
    public int countAllByUserIdAndGameId(UserId userId, GameId gameId) {
        return jpaUserAchievementRepository.countByUserIdAndGameIdAndUnlockedAtIsNotNull(userId.id(), gameId.id());
    }
}
