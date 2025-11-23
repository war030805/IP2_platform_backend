package be.kdg.platformbackend.game.infrastructure;

import be.kdg.platformbackend.achievement.infrastructure.achievement.jpa.JpaAchievementEntity;
import be.kdg.platformbackend.game.domain.Game;
import be.kdg.platformbackend.game.domain.GameRepository;
import be.kdg.platformbackend.game.infrastructure.jpa.JpaGameEntity;
import be.kdg.platformbackend.game.infrastructure.jpa.JpaGameRepository;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class DbGameRepository implements GameRepository {
    private final JpaGameRepository jpaGameRepository;


    public DbGameRepository(JpaGameRepository jpaGameRepository) {
        this.jpaGameRepository = jpaGameRepository;
    }

    @Override
    public Optional<Game> findById(UUID id) {
        return jpaGameRepository.findById(id)
                .map(JpaGameEntity::toDomain);
    }

    public void save(Game game) {
        jpaGameRepository.save(JpaGameEntity.fromDomain(game));
    }
}
