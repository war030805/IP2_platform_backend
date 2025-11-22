package be.kdg.platformbackend.library.infrastructure;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.domain.OwnedGameRepository;
import be.kdg.platformbackend.library.infrastructure.jpa.JpaOwnedGameEntity;
import be.kdg.platformbackend.library.infrastructure.jpa.JpaOwnedGameRepository;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class DbOwnedGameEntity implements OwnedGameRepository {

    private final JpaOwnedGameRepository jpaOwnedGameRepository;

    public DbOwnedGameEntity(JpaOwnedGameRepository jpaOwnedGameRepository) {
        this.jpaOwnedGameRepository = jpaOwnedGameRepository;
    }

    @Override
    public void create(OwnedGame ownedGame) {
        JpaOwnedGameEntity ownedGameEntity = JpaOwnedGameEntity.fromDomain(ownedGame);
        this.jpaOwnedGameRepository.save(ownedGameEntity);
    }

    @Override
    public Optional<OwnedGame> findByGameIdAndUserId(UUID gameId, UUID userId) {
        return this.jpaOwnedGameRepository.findByGameIdAndUserId(gameId, userId).map(JpaOwnedGameEntity::toDomain);
    }

    @Override
    public void update(OwnedGame ownedGame) {
        JpaOwnedGameEntity ownedGameEntity = jpaOwnedGameRepository.findById(ownedGame.getGameId().id()).orElseThrow(() -> new NotFoundException("OwnedGame not found"));
        ownedGameEntity.update(ownedGame);
        this.jpaOwnedGameRepository.save(ownedGameEntity);
    }
}
