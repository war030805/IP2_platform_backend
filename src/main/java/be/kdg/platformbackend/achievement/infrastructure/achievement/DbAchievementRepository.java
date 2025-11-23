package be.kdg.platformbackend.achievement.infrastructure.achievement;

import be.kdg.platformbackend.achievement.domain.achievement.Achievement;
import be.kdg.platformbackend.achievement.domain.achievement.AchievementRepository;
import be.kdg.platformbackend.achievement.infrastructure.achievement.jpa.JpaAchievementEntity;
import be.kdg.platformbackend.achievement.infrastructure.achievement.jpa.JpaAchievementRepository;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class DbAchievementRepository implements AchievementRepository {
    private final JpaAchievementRepository jpaAchievementRepository;

    public DbAchievementRepository(JpaAchievementRepository jpaAchievementRepository) {
        this.jpaAchievementRepository = jpaAchievementRepository;
    }

    @Override
    public Optional<Achievement> findById(UUID id) {
        return jpaAchievementRepository.findById(id)
                .map(JpaAchievementEntity::toDomain);
    }
}
