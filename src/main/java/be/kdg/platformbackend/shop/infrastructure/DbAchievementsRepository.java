package be.kdg.platformbackend.shop.infrastructure;

import be.kdg.platformbackend.shop.domain.AchievementsRepository;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementsRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class DbAchievementsRepository implements AchievementsRepository {

    private JpaAchievementsRepository jpaAchievementsRepository;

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
}
