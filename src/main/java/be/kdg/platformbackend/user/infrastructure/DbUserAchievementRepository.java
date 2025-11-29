package be.kdg.platformbackend.user.infrastructure;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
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
    public Optional<UserAchievement> findAllUserAchievementsByAchievementAndUser(AchievementId achievementId, UserId userId) {
        return jpaUserAchievementRepository.findAllUserAchievementsByAchievementAndUser(userId.id(), achievementId.id())
                .map(JpaUserAchievementEntity::toDomain);
    }
}
