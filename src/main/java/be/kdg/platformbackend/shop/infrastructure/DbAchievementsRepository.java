package be.kdg.platformbackend.shop.infrastructure;

import be.kdg.platformbackend.shop.domain.AchievementsRepository;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementsRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbAchievementsRepository implements AchievementsRepository {

    private final JpaAchievementsRepository jpaAchievementsRepository;

    public DbAchievementsRepository(JpaAchievementsRepository jpaAchievementsRepository) {
        this.jpaAchievementsRepository = jpaAchievementsRepository;
    }

    @Override
    public List<Achievement> findAllByGameId(GameId gameId) {
         return jpaAchievementsRepository.findAllByGameId(gameId.id())
                 .stream()
                 .map(JpaAchievementEntity::toDomain)
                 .toList();
    }

    @Override
    public Optional<Achievement> findAchievementByNameAndDescriptionOptional(String name, String description) {
        return jpaAchievementsRepository.findByNameAndDescription(name, description)
                .map(JpaAchievementEntity::toDomain);
    }

    @Override
    public Optional<Achievement> findByAchievementId(AchievementId achievementId) {
        return jpaAchievementsRepository.findById(achievementId.id())
                .map(JpaAchievementEntity::toDomain);
    }

    @Override
    public int countByGameId(GameId gameId) {
        return jpaAchievementsRepository.countByGameId(gameId.id());
    }
}
